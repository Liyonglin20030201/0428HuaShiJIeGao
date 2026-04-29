package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import com.artist.platform.entity.Draft;
import com.artist.platform.entity.DraftAnnotation;
import com.artist.platform.entity.Notification;
import com.artist.platform.entity.Orders;
import com.artist.platform.entity.PreviewShare;
import com.artist.platform.entity.SubmissionVersion;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.DraftAnnotationMapper;
import com.artist.platform.mapper.DraftMapper;
import com.artist.platform.mapper.NotificationMapper;
import com.artist.platform.mapper.OrdersMapper;
import com.artist.platform.mapper.PreviewShareMapper;
import com.artist.platform.mapper.SubmissionVersionMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.DraftService;
import com.artist.platform.service.FileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class DraftServiceImpl implements DraftService {
    
    @Autowired
    private DraftMapper draftMapper;
    
    @Autowired
    private DraftAnnotationMapper draftAnnotationMapper;
    
    @Autowired
    private PreviewShareMapper previewShareMapper;
    
    @Autowired
    private SubmissionVersionMapper submissionVersionMapper;
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Autowired
    private FileService fileService;
    
    @Value("${file.url-prefix}")
    private String urlPrefix;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Draft createDraft(Long artistId, Long orderId, String title, String versionName,
                              String content, MultipartFile file, Long parentId) {
        Draft draft = new Draft();
        draft.setArtistId(artistId);
        draft.setOrderId(orderId);
        draft.setTitle(title);
        draft.setVersionName(versionName != null ? versionName : "v1.0");
        draft.setContent(content);
        draft.setIsPrivate(1);
        draft.setParentId(parentId);
        
        if (parentId != null) {
            Draft parentDraft = draftMapper.selectById(parentId);
            if (parentDraft != null) {
                draft.setVersionNumber(parentDraft.getVersionNumber() + 1);
            } else {
                draft.setVersionNumber(1);
            }
        } else {
            draft.setVersionNumber(1);
        }
        
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileService.uploadFile(file, "draft");
            draft.setFileUrl(fileUrl);
            draft.setFileSize(file.getSize());
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null) {
                String extension = StringUtils.getFilenameExtension(originalFilename);
                draft.setFileType(extension);
            }
        }
        
        draftMapper.insert(draft);
        log.info("创建草稿：画师ID={}, 订单ID={}, 标题={}", artistId, orderId, title);
        
        return draft;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Draft updateDraft(Long draftId, Long artistId, String title, String content, MultipartFile file) {
        Draft draft = draftMapper.selectById(draftId);
        if (draft == null) {
            throw new IllegalArgumentException("草稿不存在");
        }
        if (!draft.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权修改此草稿");
        }
        
        if (title != null) {
            draft.setTitle(title);
        }
        if (content != null) {
            draft.setContent(content);
        }
        
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileService.uploadFile(file, "draft");
            draft.setFileUrl(fileUrl);
            draft.setFileSize(file.getSize());
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null) {
                String extension = StringUtils.getFilenameExtension(originalFilename);
                draft.setFileType(extension);
            }
        }
        
        draftMapper.updateById(draft);
        return draft;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDraft(Long draftId, Long artistId) {
        Draft draft = draftMapper.selectById(draftId);
        if (draft == null) {
            return false;
        }
        if (!draft.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权删除此草稿");
        }
        
        return draftMapper.deleteById(draftId) > 0;
    }
    
    @Override
    public Draft getDraftById(Long draftId, Long artistId) {
        Draft draft = draftMapper.selectById(draftId);
        if (draft == null) {
            return null;
        }
        if (!draft.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权访问此草稿");
        }
        return draft;
    }
    
    @Override
    public Page<Draft> getArtistDrafts(Long artistId, Long orderId, int page, int size) {
        Page<Draft> pageObj = new Page<>(page, size);
        
        LambdaQueryWrapper<Draft> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Draft::getArtistId, artistId);
        if (orderId != null) {
            wrapper.eq(Draft::getOrderId, orderId);
        }
        wrapper.eq(Draft::getDeleted, 0);
        wrapper.orderByDesc(Draft::getCreateTime);
        
        return draftMapper.selectPage(pageObj, wrapper);
    }
    
    @Override
    public List<Draft> getDraftVersions(Long draftId, Long artistId) {
        Draft draft = draftMapper.selectById(draftId);
        if (draft == null) {
            return null;
        }
        
        Long rootParentId = draft.getParentId();
        while (rootParentId != null) {
            Draft parentDraft = draftMapper.selectById(rootParentId);
            if (parentDraft == null || parentDraft.getParentId() == null) {
                break;
            }
            rootParentId = parentDraft.getParentId();
        }
        
        if (rootParentId == null) {
            rootParentId = draftId;
        }
        
        return draftMapper.selectList(
                new LambdaQueryWrapper<Draft>()
                        .eq(Draft::getParentId, rootParentId)
                        .or()
                        .eq(Draft::getId, rootParentId)
                        .eq(Draft::getArtistId, artistId)
                        .eq(Draft::getDeleted, 0)
                        .orderByAsc(Draft::getVersionNumber)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PreviewShare generatePreviewShare(Long draftId, Long artistId, Long orderId,
                                               Integer expireHours, Boolean watermarkEnabled) {
        Draft draft = draftMapper.selectById(draftId);
        if (draft == null) {
            throw new IllegalArgumentException("草稿不存在");
        }
        if (!draft.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此草稿");
        }
        
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        PreviewShare previewShare = new PreviewShare();
        previewShare.setDraftId(draftId);
        previewShare.setOrderId(orderId);
        previewShare.setArtistId(artistId);
        previewShare.setCustomerId(order.getCustomerId());
        previewShare.setShareToken(IdUtil.simpleUUID());
        previewShare.setViewCount(0);
        previewShare.setIsActive(1);
        previewShare.setWatermarkEnabled(watermarkEnabled != null && watermarkEnabled ? 1 : 0);
        
        if (expireHours != null && expireHours > 0) {
            previewShare.setExpireTime(LocalDateTime.now().plusHours(expireHours));
        }
        
        previewShare.setShareUrl(urlPrefix + "api/preview/share/" + previewShare.getShareToken());
        
        previewShareMapper.insert(previewShare);
        log.info("生成预览分享链接：草稿ID={}, 分享令牌={}", draftId, previewShare.getShareToken());
        
        return previewShare;
    }
    
    @Override
    public PreviewShare getPreviewShareByToken(String shareToken, Long customerId) {
        PreviewShare share = previewShareMapper.selectOne(
                new LambdaQueryWrapper<PreviewShare>()
                        .eq(PreviewShare::getShareToken, shareToken)
                        .eq(PreviewShare::getIsActive, 1)
                        .eq(PreviewShare::getDeleted, 0)
        );
        
        if (share == null) {
            throw new IllegalArgumentException("分享链接不存在或已失效");
        }
        
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("分享链接已过期");
        }
        
        if (!share.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权访问此分享链接");
        }
        
        share.setViewCount(share.getViewCount() + 1);
        previewShareMapper.updateById(share);
        
        return share;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftAnnotation addAnnotation(Long shareId, Long customerId, String annotationText,
                                           BigDecimal positionX, BigDecimal positionY,
                                           String color, Integer pageNumber) {
        PreviewShare share = previewShareMapper.selectById(shareId);
        if (share == null) {
            throw new IllegalArgumentException("分享链接不存在");
        }
        
        if (share.getIsActive() == null || share.getIsActive() == 0) {
            throw new IllegalArgumentException("分享链接已失效");
        }
        
        if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("分享链接已过期");
        }
        
        if (!share.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权添加标注");
        }
        
        DraftAnnotation annotation = new DraftAnnotation();
        annotation.setShareId(shareId);
        annotation.setDraftId(share.getDraftId());
        annotation.setCustomerId(customerId);
        annotation.setAnnotationText(annotationText);
        annotation.setPositionX(positionX);
        annotation.setPositionY(positionY);
        annotation.setColor(color != null ? color : "#FF0000");
        annotation.setPageNumber(pageNumber != null ? pageNumber : 1);
        annotation.setIsResolved(0);
        
        draftAnnotationMapper.insert(annotation);
        log.info("添加标注：分享ID={}, 客户ID={}", shareId, customerId);
        
        sendAnnotationNotification(share, annotation, customerId);
        
        return annotation;
    }
    
    private void sendAnnotationNotification(PreviewShare share, DraftAnnotation annotation, Long customerId) {
        User customer = userMapper.selectById(customerId);
        String customerName = customer != null ? 
                (customer.getNickname() != null ? customer.getNickname() : customer.getUsername()) : "客户";
        
        Draft draft = draftMapper.selectById(share.getDraftId());
        String draftTitle = draft != null ? draft.getTitle() : "草稿";
        
        Notification notification = new Notification();
        notification.setUserId(share.getArtistId());
        notification.setTitle("客户对预览稿件添加了新标注");
        notification.setContent("您分享的草稿【" + draftTitle + "】收到客户【" + customerName + 
                "】的新标注：" + (annotation.getAnnotationText().length() > 50 
                ? annotation.getAnnotationText().substring(0, 50) + "..." 
                : annotation.getAnnotationText()));
        notification.setType("DRAFT_ANNOTATION");
        notification.setRelatedId(annotation.getId());
        notification.setIsRead(0);
        
        notificationMapper.insert(notification);
        
        Orders order = ordersMapper.selectById(share.getOrderId());
        Long orderCustomerId = order != null ? order.getCustomerId() : customerId;
        Long orderArtistId = order != null ? order.getArtistId() : share.getArtistId();
        
        OrderMessage message = OrderMessage.builder()
                .orderId(share.getOrderId())
                .orderNo("ANNOTATION_" + annotation.getId())
                .oldStatus(0)
                .newStatus(0)
                .customerId(orderCustomerId)
                .artistId(orderArtistId)
                .title("新标注通知")
                .messageType("DRAFT_ANNOTATION")
                .build();
        
        messageProducer.sendNotificationMessage(message);
        
        log.info("已向画师{}发送新标注通知", share.getArtistId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resolveAnnotation(Long annotationId, Long artistId) {
        DraftAnnotation annotation = draftAnnotationMapper.selectById(annotationId);
        if (annotation == null) {
            return false;
        }
        
        PreviewShare share = previewShareMapper.selectById(annotation.getShareId());
        if (share == null || !share.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此标注");
        }
        
        annotation.setIsResolved(1);
        annotation.setResolvedTime(LocalDateTime.now());
        
        return draftAnnotationMapper.updateById(annotation) > 0;
    }
    
    @Override
    public List<DraftAnnotation> getDraftAnnotations(Long draftId) {
        return draftAnnotationMapper.selectList(
                new LambdaQueryWrapper<DraftAnnotation>()
                        .eq(DraftAnnotation::getDraftId, draftId)
                        .eq(DraftAnnotation::getDeleted, 0)
                        .orderByDesc(DraftAnnotation::getCreateTime)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubmissionVersion submitFinalVersion(Long orderId, Long artistId, String versionName,
                                                  String description, MultipartFile file, String thumbnailUrl) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        
        Long maxVersion = submissionVersionMapper.selectCount(
                new LambdaQueryWrapper<SubmissionVersion>()
                        .eq(SubmissionVersion::getOrderId, orderId)
                        .eq(SubmissionVersion::getDeleted, 0)
        );
        
        SubmissionVersion submission = new SubmissionVersion();
        submission.setOrderId(orderId);
        submission.setArtistId(artistId);
        submission.setVersionName(versionName != null ? versionName : "v" + (maxVersion + 1));
        submission.setVersionNumber(maxVersion.intValue() + 1);
        submission.setDescription(description);
        submission.setThumbnailUrl(thumbnailUrl);
        submission.setIsFinal(1);
        submission.setDepositPaid(order.getStatus() >= 2 ? 1 : 0);
        submission.setFinalPaid(order.getStatus() >= 5 ? 1 : 0);
        
        if (file != null && !file.isEmpty()) {
            String fileUrl = fileService.uploadFile(file, "submission");
            submission.setFileUrl(fileUrl);
            submission.setFileSize(file.getSize());
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null) {
                String extension = StringUtils.getFilenameExtension(originalFilename);
                submission.setFileType(extension);
            }
        }
        
        submissionVersionMapper.insert(submission);
        log.info("提交稿件版本：订单ID={}, 版本={}", orderId, submission.getVersionName());
        
        return submission;
    }
    
    @Override
    public Page<SubmissionVersion> getOrderSubmissions(Long orderId, int page, int size) {
        Page<SubmissionVersion> pageObj = new Page<>(page, size);
        
        return submissionVersionMapper.selectPage(pageObj,
                new LambdaQueryWrapper<SubmissionVersion>()
                        .eq(SubmissionVersion::getOrderId, orderId)
                        .eq(SubmissionVersion::getDeleted, 0)
                        .orderByDesc(SubmissionVersion::getVersionNumber)
        );
    }
    
    @Override
    public SubmissionVersion getSubmissionById(Long submissionId, Long userId) {
        SubmissionVersion submission = submissionVersionMapper.selectById(submissionId);
        if (submission == null) {
            return null;
        }
        
        Orders order = ordersMapper.selectById(submission.getOrderId());
        if (order == null) {
            return null;
        }
        
        if (!order.getCustomerId().equals(userId) && !order.getArtistId().equals(userId)) {
            throw new IllegalArgumentException("无权访问此稿件");
        }
        
        return submission;
    }
    
    @Override
    public boolean isDownloadAllowed(Long submissionId, Long userId) {
        SubmissionVersion submission = submissionVersionMapper.selectById(submissionId);
        if (submission == null) {
            return false;
        }
        
        Orders order = ordersMapper.selectById(submission.getOrderId());
        if (order == null) {
            return false;
        }
        
        if (order.getArtistId().equals(userId)) {
            return true;
        }
        
        return submission.getDepositPaid() == 1 || submission.getFinalPaid() == 1;
    }
}
