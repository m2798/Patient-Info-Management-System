-- 患者信息管理系统数据库建表脚本
-- 基于系统概要设计报告第4章

CREATE DATABASE IF NOT EXISTS patient_management DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE patient_management;

-- 系统用户表
CREATE TABLE sys_user (
    user_id VARCHAR(20) PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    department VARCHAR(100) COMMENT '所属科室',
    phone VARCHAR(15) COMMENT '联系电话',
    role ENUM('RECEPTIONIST','DOCTOR','NURSE','PHARMACIST','FINANCE','ADMIN','MANAGER') NOT NULL COMMENT '角色',
    status ENUM('ACTIVE','LOCKED','DISABLED') DEFAULT 'ACTIVE' COMMENT '账号状态',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 患者信息表
CREATE TABLE patient_info (
    patient_id VARCHAR(20) PRIMARY KEY COMMENT '患者唯一ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender ENUM('M','F','O') NOT NULL COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    id_card VARCHAR(18) UNIQUE NOT NULL COMMENT '身份证号',
    phone VARCHAR(15) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '地址',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(15) COMMENT '紧急联系电话',
    medical_history TEXT COMMENT '既往病史',
    status ENUM('OUTPATIENT','HOSPITALIZED','DISCHARGED') DEFAULT 'OUTPATIENT' COMMENT '患者状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted BOOLEAN DEFAULT FALSE COMMENT '软删除',
    INDEX idx_name (name),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者信息表';

-- 医生日程表
CREATE TABLE doctor_schedule (
    schedule_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日程ID',
    doctor_id VARCHAR(20) NOT NULL COMMENT '医生ID',
    work_date DATE NOT NULL COMMENT '工作日期',
    time_slot VARCHAR(20) NOT NULL COMMENT '时间段 如 09:00-09:30',
    max_appointments INT DEFAULT 10 COMMENT '最大预约数',
    current_appointments INT DEFAULT 0 COMMENT '当前已预约数',
    is_available BOOLEAN DEFAULT TRUE COMMENT '是否可预约',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_doctor_date_slot (doctor_id, work_date, time_slot),
    FOREIGN KEY (doctor_id) REFERENCES sys_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生日程表';

-- 预约调度表
CREATE TABLE appointment (
    appoint_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    doctor_id VARCHAR(20) NOT NULL COMMENT '医生ID',
    schedule_date DATE NOT NULL COMMENT '预约日期',
    time_slot VARCHAR(20) NOT NULL COMMENT '预约时段',
    status ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'PENDING' COMMENT '预约状态',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES sys_user(user_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_schedule_date (schedule_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约调度表';

-- 医疗记录表
CREATE TABLE medical_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '病历ID',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    doctor_id VARCHAR(20) NOT NULL COMMENT '医生ID',
    appointment_id BIGINT COMMENT '关联预约ID',
    visit_date DATETIME NOT NULL COMMENT '就诊时间',
    chief_complaint TEXT COMMENT '主诉',
    diagnosis TEXT COMMENT '诊断结果',
    treatment_plan TEXT COMMENT '治疗方案',
    vital_signs VARCHAR(200) COMMENT '生命体征',
    is_deleted BOOLEAN DEFAULT FALSE COMMENT '软删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES sys_user(user_id),
    FOREIGN KEY (appointment_id) REFERENCES appointment(appoint_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_doctor_id (doctor_id),
    INDEX idx_visit_date (visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医疗记录表';

-- 药品库存表
CREATE TABLE drug_inventory (
    drug_id VARCHAR(20) PRIMARY KEY COMMENT '药品ID',
    drug_name VARCHAR(100) NOT NULL COMMENT '药品名称',
    category VARCHAR(50) COMMENT '药品类别',
    specification VARCHAR(100) COMMENT '规格',
    unit VARCHAR(10) COMMENT '单位',
    stock_qty INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    threshold INT NOT NULL DEFAULT 10 COMMENT '预警阈值',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    location VARCHAR(50) COMMENT '库位',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_stock_qty (stock_qty),
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品库存表';

-- 处方主表
CREATE TABLE prescription (
    presc_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '处方ID',
    record_id BIGINT NOT NULL COMMENT '关联病历ID',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    doctor_id VARCHAR(20) NOT NULL COMMENT '开方医生ID',
    presc_date DATETIME NOT NULL COMMENT '开方日期',
    status ENUM('PRESCRIBED','CHECKED','EXECUTED','CANCELLED') DEFAULT 'PRESCRIBED' COMMENT '处方状态',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '处方总金额',
    check_user_id VARCHAR(20) COMMENT '核对人ID',
    check_time DATETIME COMMENT '核对时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (record_id) REFERENCES medical_record(record_id),
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES sys_user(user_id),
    INDEX idx_record_id (record_id),
    INDEX idx_patient_id (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方主表';

-- 处方明细表
CREATE TABLE prescription_detail (
    detail_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '明细ID',
    presc_id BIGINT NOT NULL COMMENT '处方ID',
    drug_id VARCHAR(20) NOT NULL COMMENT '药品ID',
    dosage VARCHAR(50) NOT NULL COMMENT '单次用量',
    frequency VARCHAR(50) NOT NULL COMMENT '用药频次',
    duration INT NOT NULL COMMENT '用药天数',
    quantity INT NOT NULL COMMENT '药品数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    subtotal DECIMAL(10,2) COMMENT '小计',
    FOREIGN KEY (presc_id) REFERENCES prescription(presc_id) ON DELETE CASCADE,
    FOREIGN KEY (drug_id) REFERENCES drug_inventory(drug_id),
    INDEX idx_presc_id (presc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方明细表';

-- 用药记录表
CREATE TABLE medication_record (
    med_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用药记录ID',
    presc_id BIGINT NOT NULL COMMENT '处方ID',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    drug_id VARCHAR(20) NOT NULL COMMENT '药品ID',
    administer_time DATETIME NOT NULL COMMENT '用药执行时间',
    dosage_taken VARCHAR(50) COMMENT '实际用量',
    administered_by VARCHAR(20) COMMENT '执行人ID',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (presc_id) REFERENCES prescription(presc_id),
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id),
    FOREIGN KEY (drug_id) REFERENCES drug_inventory(drug_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_presc_id (presc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用药记录表';

-- 账单表
CREATE TABLE bill (
    bill_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '账单ID',
    bill_number VARCHAR(50) UNIQUE NOT NULL COMMENT '账单编号',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    record_id BIGINT COMMENT '关联病历ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    insurance_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '医保金额',
    self_pay_amount DECIMAL(10,2) NOT NULL COMMENT '自付金额',
    paid_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '实付金额',
    status ENUM('UNPAID','PAID','REFUNDED','INSURANCE') DEFAULT 'UNPAID' COMMENT '账单状态',
    generate_user_id VARCHAR(20) COMMENT '生成人ID',
    generate_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    pay_time DATETIME COMMENT '支付时间',
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id),
    FOREIGN KEY (record_id) REFERENCES medical_record(record_id),
    INDEX idx_patient_id (patient_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账单表';

-- 保险索赔表
CREATE TABLE insurance_claim (
    claim_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '索赔ID',
    bill_id BIGINT NOT NULL COMMENT '关联账单ID',
    patient_id VARCHAR(20) NOT NULL COMMENT '患者ID',
    claim_number VARCHAR(50) UNIQUE NOT NULL COMMENT '索赔单号',
    claim_amount DECIMAL(10,2) NOT NULL COMMENT '索赔金额',
    claim_materials TEXT COMMENT '理赔材料',
    status ENUM('PENDING','SUBMITTED','APPROVED','REJECTED','RECEIVED') DEFAULT 'PENDING' COMMENT '索赔状态',
    submit_time DATETIME COMMENT '提交时间',
    response_time DATETIME COMMENT '反馈时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (bill_id) REFERENCES bill(bill_id),
    FOREIGN KEY (patient_id) REFERENCES patient_info(patient_id),
    INDEX idx_bill_id (bill_id),
    INDEX idx_patient_id (patient_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险索赔表';

-- 操作日志表
CREATE TABLE operation_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id VARCHAR(20) NOT NULL COMMENT '操作用户ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型',
    target_table VARCHAR(50) COMMENT '目标表名',
    target_id VARCHAR(100) COMMENT '目标记录ID',
    old_value TEXT COMMENT '修改前值',
    new_value TEXT COMMENT '修改后值',
    ip_address VARCHAR(45) COMMENT 'IP地址',
    trace_id VARCHAR(64) COMMENT '追踪ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_operation_type (operation_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化管理员账号 admin/admin123 (MD5)
INSERT INTO sys_user (user_id, username, password_hash, real_name, role, status)
VALUES ('U0001', 'admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 'ADMIN', 'ACTIVE');

-- 初始化测试药品
INSERT INTO drug_inventory (drug_id, drug_name, category, specification, unit, stock_qty, threshold, unit_price, location)
VALUES
('D001', '阿莫西林胶囊', '抗生素', '0.25g*24粒', '盒', 500, 50, 15.00, 'A-01-01'),
('D002', '布洛芬缓释胶囊', '解热镇痛', '0.3g*20粒', '盒', 300, 30, 22.00, 'A-01-02'),
('D003', '复方甘草片', '止咳化痰', '100片', '瓶', 200, 20, 8.50, 'A-02-01'),
('D004', '氯化钠注射液', '输液', '500ml', '瓶', 1000, 100, 3.50, 'B-01-01'),
('D005', '阿司匹林肠溶片', '心血管', '100mg*30片', '盒', 400, 40, 18.00, 'A-01-03');
