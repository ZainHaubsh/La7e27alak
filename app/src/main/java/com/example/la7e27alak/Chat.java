package com.example.la7e27alak;
public class Chat {
    private String shopID;
    private String customerID;
    private String chatName;
    private String lastMessage;

    public Chat(String chatId, String shopID, String customerID, String chatName, String lastMessage) {
        this.shopID = shopID;
        this.customerID = customerID;
        this.chatName = chatName;
        this.lastMessage = lastMessage;
    }

    public String getShopID() {
        return shopID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getChatName() {
        return chatName;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
