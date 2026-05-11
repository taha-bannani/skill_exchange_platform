CREATE DATABASE SkillExchangeDB;
GO
USE SkillExchangeDB;
GO

CREATE TABLE admins (
    id INT PRIMARY KEY IDENTITY(1,1),
    email VARCHAR(255) UNIQUE NOT NULL,
    pw_hash VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    last_login DATETIME NULL,
    role VARCHAR(50) DEFAULT 'admin'
);

CREATE TABLE users (
    id INT PRIMARY KEY IDENTITY(1,1),
    email VARCHAR(255) UNIQUE NOT NULL,
    pw_hash VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    last_login DATETIME NULL,
    username VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    bio TEXT NULL,
    is_active BIT DEFAULT 1,
    ban_count INT DEFAULT 0,
    banned_until DATETIME NULL,
    role VARCHAR(50) DEFAULT 'user',
    total_exchanges INT DEFAULT 0,
    average_rating DECIMAL(3,2) DEFAULT 0.00
);

CREATE TABLE skills (
    id INT PRIMARY KEY IDENTITY(1,1),
    name VARCHAR(200) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT NULL,
    offer_count INT DEFAULT 0,
    request_count INT DEFAULT 0,
    trending_score DECIMAL(10,2) DEFAULT 0.00,
    created_at DATETIME DEFAULT GETDATE()
);

CREATE TABLE courses (
    id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT NOT NULL,
    skill_id INT NOT NULL,
    title VARCHAR(300) NOT NULL,
    description TEXT NULL,
    level VARCHAR(50) CHECK (level IN ('beginner', 'intermediate', 'pro')),
    file_path VARCHAR(500) NULL,
    file_name VARCHAR(300) NULL,
    file_type VARCHAR(50) NULL,
    created_at DATETIME DEFAULT GETDATE(),
    is_active BIT DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

CREATE TABLE exchanges (
    id INT PRIMARY KEY IDENTITY(1,1),
    requester_id INT NOT NULL,
    receiver_id INT NOT NULL,
    skill_offered_id INT NOT NULL,
    skill_requested_id INT NOT NULL,
    course_offered_id INT NULL,
    course_requested_id INT NULL,
    status VARCHAR(50) DEFAULT 'pending' CHECK (status IN ('pending', 'accepted', 'rejected', 'cancelled', 'completed')),
    matching_type VARCHAR(50) DEFAULT 'manual' CHECK (matching_type IN ('automatic', 'manual')),
    created_at DATETIME DEFAULT GETDATE(),
    updated_at DATETIME DEFAULT GETDATE(),
    completed_at DATETIME NULL,
    FOREIGN KEY (requester_id) REFERENCES users(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id),
    FOREIGN KEY (skill_offered_id) REFERENCES skills(id),
    FOREIGN KEY (skill_requested_id) REFERENCES skills(id),
    FOREIGN KEY (course_offered_id) REFERENCES courses(id),
    FOREIGN KEY (course_requested_id) REFERENCES courses(id)
);

CREATE TABLE reviews (
    id INT PRIMARY KEY IDENTITY(1,1),
    course_id INT NOT NULL,
    reviewer_id INT NOT NULL,
    reviewee_id INT NOT NULL,
    exchange_id INT NOT NULL,
    rating INT CHECK (rating >= 1 AND rating <= 5),
    comment TEXT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewer_id) REFERENCES users(id),
    FOREIGN KEY (reviewee_id) REFERENCES users(id),
    FOREIGN KEY (exchange_id) REFERENCES exchanges(id),
    UNIQUE(course_id, reviewer_id, exchange_id)
);

CREATE TABLE notifications (
    id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT NOT NULL,
    title VARCHAR(300) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(100) DEFAULT 'info',
    is_read BIT DEFAULT 0,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE auth_tokens (
    id INT PRIMARY KEY IDENTITY(1,1),
    user_id INT NOT NULL,
    token VARCHAR(500) NOT NULL,
    user_type VARCHAR(50) NOT NULL,
    expires_at DATETIME NOT NULL,
    created_at DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert sample admin (password: admin123)
INSERT INTO admins (email, pw_hash) VALUES ('admin@skillexchange.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqhmM6JGKpS4G3R1G2JH8YpfB0Bqy');

-- Insert sample skills
INSERT INTO skills (name, category, description) VALUES 
('Java Programming', 'Programming', 'Core Java development'),
('Python Development', 'Programming', 'Python programming'),
('UI/UX Design', 'Design', 'UI/UX design skills'),
('Data Analysis', 'Data Science', 'Data analysis'),
('Machine Learning', 'Data Science', 'ML algorithms'),
('React.js', 'Web Development', 'React frontend'),
('Node.js', 'Web Development', 'Node backend'),
('Digital Marketing', 'Marketing', 'Marketing skills'),
('Photography', 'Creative', 'Photography'),
('Video Editing', 'Creative', 'Video editing');

-- Insert sample users (password: password123 for all)
INSERT INTO users (email, pw_hash, username, full_name, bio) VALUES 
('john@email.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqhmM6JGKpS4G3R1G2JH8YpfB0Bqy', 'johndoe', 'John Doe', 'Full stack developer'),
('jane@email.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqhmM6JGKpS4G3R1G2JH8YpfB0Bqy', 'janesmith', 'Jane Smith', 'UI/UX designer'),
('mike@email.com', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqhmM6JGKpS4G3R1G2JH8YpfB0Bqy', 'mikewilson', 'Mike Wilson', 'Data scientist');