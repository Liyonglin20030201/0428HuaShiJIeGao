package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.dto.ChatMessageDTO;
import com.artist.platform.dto.ChatRoomDTO;
import com.artist.platform.entity.ChatMessage;
import com.artist.platform.entity.ChatRoom;
import com.artist.platform.entity.Orders;
import com.artist.platform.entity.Quote;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.ChatMessageMapper;
import com.artist.platform.mapper.ChatRoomMapper;
import com.artist.platform.mapper.OrdersMapper;
import com.artist.platform.mapper.QuoteMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.service.ChatService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {
    
    @Autowired
    private ChatRoomMapper chatRoomMapper;
    
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private QuoteMapper quoteMapper;
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatRoomDTO createOrGetChatRoom(Long userId, String roomType, Long relatedId) {
        Long customerId = null;
        Long artistId = null;
        
        if ("QUOTE".equals(roomType)) {
            Quote quote = quoteMapper.selectById(relatedId);
            if (quote == null) {
                throw new IllegalArgumentException("报价不存在");
            }
            customerId = quote.getArtistId().equals(userId) ? null : null;
            artistId = quote.getArtistId();
            
            if (quote.getArtistId().equals(userId)) {
                Quote q = quoteMapper.selectById(relatedId);
            }
            
        } else if ("ORDER".equals(roomType)) {
            Orders order = ordersMapper.selectById(relatedId);
            if (order == null) {
                throw new IllegalArgumentException("订单不存在");
            }
            customerId = order.getCustomerId();
            artistId = order.getArtistId();
        }
        
        if (customerId == null && artistId != null && "QUOTE".equals(roomType)) {
            Quote quote = quoteMapper.selectById(relatedId);
            if (quote != null) {
                return null;
            }
        }
        
        ChatRoom existingRoom = chatRoomMapper.selectOne(
                new LambdaQueryWrapper<ChatRoom>()
                        .eq(ChatRoom::getRoomType, roomType)
                        .eq(ChatRoom::getRelatedId, relatedId)
                        .eq(ChatRoom::getDeleted, 0)
        );
        
        if (existingRoom != null) {
            return convertToRoomDTO(existingRoom, userId);
        }
        
        if ("QUOTE".equals(roomType)) {
            Quote quote = quoteMapper.selectById(relatedId);
            if (quote == null) {
                throw new IllegalArgumentException("报价不存在");
            }
        }
        
        ChatRoom newRoom = new ChatRoom();
        newRoom.setRoomNo("CHAT" + IdUtil.getSnowflakeNextIdStr());
        newRoom.setRoomType(roomType);
        newRoom.setRelatedId(relatedId);
        newRoom.setCustomerId(customerId);
        newRoom.setArtistId(artistId);
        newRoom.setIsActive(1);
        
        chatRoomMapper.insert(newRoom);
        
        log.info("创建聊天室：房间号{}，类型{}，关联ID{}", newRoom.getRoomNo(), roomType, relatedId);
        
        return convertToRoomDTO(newRoom, userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage sendMessage(Long senderId, Long roomId, String messageType, String content,
                                    String fileUrl, String fileName, Long fileSize, String quoteData) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("聊天室不存在");
        }
        
        Long receiverId = null;
        if (room.getCustomerId() != null && room.getCustomerId().equals(senderId)) {
            receiverId = room.getArtistId();
        } else if (room.getArtistId() != null && room.getArtistId().equals(senderId)) {
            receiverId = room.getCustomerId();
        }
        
        if (receiverId == null) {
            throw new IllegalArgumentException("无法确定接收方");
        }
        
        ChatMessage message = new ChatMessage();
        message.setMessageNo("MSG" + IdUtil.getSnowflakeNextIdStr());
        message.setRoomId(roomId);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setFileUrl(fileUrl);
        message.setFileName(fileName);
        message.setFileSize(fileSize);
        message.setQuoteData(quoteData);
        message.setIsRead(0);
        message.setIsWithdrawn(0);
        
        chatMessageMapper.insert(message);
        
        room.setLastMessage(content != null ? (content.length() > 100 ? content.substring(0, 100) : content) : 
                ("QUOTE_TEMPLATE".equals(messageType) ? "[报价模板]" : "[文件]"));
        room.setLastMessageTime(LocalDateTime.now());
        chatRoomMapper.updateById(room);
        
        log.info("发送消息：消息号{}，房间ID{}，类型{}", message.getMessageNo(), roomId, messageType);
        
        return message;
    }
    
    @Override
    public Page<ChatMessageDTO> getMessageHistory(Long userId, Long roomId, int page, int size) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("聊天室不存在");
        }
        
        Page<ChatMessage> messagePage = new Page<>(page, size);
        
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getRoomId, roomId);
        wrapper.eq(ChatMessage::getDeleted, 0);
        wrapper.orderByDesc(ChatMessage::getCreateTime);
        
        chatMessageMapper.selectPage(messagePage, wrapper);
        
        Page<ChatMessageDTO> dtoPage = new Page<>(messagePage.getCurrent(), messagePage.getSize(), messagePage.getTotal());
        dtoPage.setRecords(messagePage.getRecords().stream()
                .map(msg -> convertToMessageDTO(msg, userId))
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<ChatRoomDTO> getUserChatRooms(Long userId, int page, int size) {
        Page<ChatRoom> roomPage = new Page<>(page, size);
        
        LambdaQueryWrapper<ChatRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .eq(ChatRoom::getCustomerId, userId)
                .or()
                .eq(ChatRoom::getArtistId, userId)
        );
        wrapper.eq(ChatRoom::getDeleted, 0);
        wrapper.orderByDesc(ChatRoom::getLastMessageTime);
        wrapper.orderByDesc(ChatRoom::getCreateTime);
        
        chatRoomMapper.selectPage(roomPage, wrapper);
        
        Page<ChatRoomDTO> dtoPage = new Page<>(roomPage.getCurrent(), roomPage.getSize(), roomPage.getTotal());
        dtoPage.setRecords(roomPage.getRecords().stream()
                .map(room -> convertToRoomDTO(room, userId))
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markMessageAsRead(Long messageId, Long userId) {
        ChatMessage message = chatMessageMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        if (!message.getReceiverId().equals(userId)) {
            return false;
        }
        
        message.setIsRead(1);
        message.setReadTime(LocalDateTime.now());
        return chatMessageMapper.updateById(message) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markRoomMessagesAsRead(Long roomId, Long userId) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            return false;
        }
        
        Long receiverId = userId;
        
        return chatMessageMapper.update(null,
                new LambdaUpdateWrapper<ChatMessage>()
                        .eq(ChatMessage::getRoomId, roomId)
                        .eq(ChatMessage::getReceiverId, receiverId)
                        .eq(ChatMessage::getIsRead, 0)
                        .eq(ChatMessage::getDeleted, 0)
                        .set(ChatMessage::getIsRead, 1)
                        .set(ChatMessage::getReadTime, LocalDateTime.now())
        ) > 0;
    }
    
    @Override
    public int getUnreadMessageCount(Long userId) {
        return chatMessageMapper.selectCount(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getReceiverId, userId)
                        .eq(ChatMessage::getIsRead, 0)
                        .eq(ChatMessage::getDeleted, 0)
        ).intValue();
    }
    
    @Override
    public ChatRoomDTO getChatRoomById(Long roomId, Long userId) {
        ChatRoom room = chatRoomMapper.selectById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("聊天室不存在");
        }
        return convertToRoomDTO(room, userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean withdrawMessage(Long messageId, Long userId) {
        ChatMessage message = chatMessageMapper.selectById(messageId);
        if (message == null) {
            return false;
        }
        if (!message.getSenderId().equals(userId)) {
            return false;
        }
        
        message.setIsWithdrawn(1);
        return chatMessageMapper.updateById(message) > 0;
    }
    
    private ChatRoomDTO convertToRoomDTO(ChatRoom room, Long userId) {
        ChatRoomDTO dto = new ChatRoomDTO();
        BeanUtils.copyProperties(room, dto);
        
        Long otherUserId = null;
        if (room.getCustomerId() != null && room.getCustomerId().equals(userId)) {
            otherUserId = room.getArtistId();
            dto.setArtistId(room.getArtistId());
        } else if (room.getArtistId() != null && room.getArtistId().equals(userId)) {
            otherUserId = room.getCustomerId();
            dto.setCustomerId(room.getCustomerId());
        }
        
        if (otherUserId != null) {
            User otherUser = userMapper.selectById(otherUserId);
            if (otherUser != null) {
                if (room.getCustomerId() != null && room.getCustomerId().equals(userId)) {
                    dto.setArtistName(otherUser.getNickname() != null ? otherUser.getNickname() : otherUser.getUsername());
                    dto.setArtistAvatar(otherUser.getAvatar());
                } else {
                    dto.setCustomerName(otherUser.getNickname() != null ? otherUser.getNickname() : otherUser.getUsername());
                    dto.setCustomerAvatar(otherUser.getAvatar());
                }
            }
        }
        
        int unreadCount = chatMessageMapper.selectCount(
                new LambdaQueryWrapper<ChatMessage>()
                        .eq(ChatMessage::getRoomId, room.getId())
                        .eq(ChatMessage::getReceiverId, userId)
                        .eq(ChatMessage::getIsRead, 0)
                        .eq(ChatMessage::getDeleted, 0)
        ).intValue();
        dto.setUnreadCount(unreadCount);
        
        return dto;
    }
    
    private ChatMessageDTO convertToMessageDTO(ChatMessage message, Long userId) {
        ChatMessageDTO dto = new ChatMessageDTO();
        BeanUtils.copyProperties(message, dto);
        
        if (message.getIsWithdrawn() != null && message.getIsWithdrawn() == 1) {
            dto.setContent("[消息已撤回]");
            dto.setFileUrl(null);
            dto.setFileName(null);
            dto.setQuoteData(null);
        }
        
        User sender = userMapper.selectById(message.getSenderId());
        if (sender != null) {
            dto.setSenderName(sender.getNickname() != null ? sender.getNickname() : sender.getUsername());
            dto.setSenderAvatar(sender.getAvatar());
        }
        
        return dto;
    }
}
