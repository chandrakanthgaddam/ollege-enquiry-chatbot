-- MySQL Reference Schema for AI-Powered College Enquiry Chatbot
CREATE DATABASE IF NOT EXISTS college_chatbot;
USE college_chatbot;

CREATE TABLE IF NOT EXISTS college_faq (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(80) NOT NULL,
    question VARCHAR(300) NOT NULL,
    answer TEXT NOT NULL,
    keywords VARCHAR(300),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    source VARCHAR(40) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chat_session_created (session_id, created_at)
);

CREATE TABLE IF NOT EXISTS enquiry_ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    course_interest VARCHAR(120) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
