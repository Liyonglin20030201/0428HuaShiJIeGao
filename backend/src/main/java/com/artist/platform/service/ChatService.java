package com.artist.platform.service;

import com.artist.platform.dto.ChatMessageDTO;
import com.artist.platform.dto.ChatRoomDTO;
import com.artist.platform.entity.ChatMessage;
import com.artist.platform.entity.ChatRoom;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

public interface ChatService {
    
    ChatRoomDTO createOrGetChatRoom(Long userId, String roomType, Long relatedId);
    
    ChatMessage sendMessage(Long senderId, Long roomId, String messageType, String content,
                              String fileUrl, String fileName, Long fileSize, String quoteData);
    
    Page<ChatMessageDTO> getMessageHistory(Long userId, Long roomId, int page, int size);
    
    Page<ChatRoomDTO> getUserChatRooms(Long userId, int page, int size);
    
    boolean markMessageAsRead(Long messageId, Long userId);
    
    boolean markRoomMessagesAsRead(Long roomId, Long userId);
    
    int getUnreadMessageCount(Long userId);
    
    ChatRoomDTO getChatRoomById(Long roomId, Long userId);
    
    boolean withdrawMessage(Long messageId, Long userId);
}
