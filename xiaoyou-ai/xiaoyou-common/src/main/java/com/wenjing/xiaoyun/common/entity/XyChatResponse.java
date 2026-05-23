package com.wenjing.xiaoyun.common.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @author jiangshizhang
 * @version 1.0
 * @description: 结果返回值
 * @date 2025/5/26 11:36
 */
@Data
public class XyChatResponse implements Serializable {

    private static final long serialVersionUID = 1L;
    private String result;
}