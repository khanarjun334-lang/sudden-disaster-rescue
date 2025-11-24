package com.niit.qgj.notify;

import com.niit.qgj.entity.enums.Channel;
import com.niit.qgj.entity.enums.AudienceType;

public class NotificationEvent {
    public String sceneCode;
    public Channel channel;
    public String title;
    public String content;
    public AudienceType audienceType;
    public Long receiverUserId;
    public Long templateId;
    public Long strategyId;
    public String role;
}
