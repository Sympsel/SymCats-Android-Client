package com.sympsel.symcats.model

import com.sympsel.symcats.model.enums.FilePurpose

/**
 * 上传成功后的文件标识、访问 URL 和元数据。
 */
data class UploadedFile(
    val fileId: String,
    val url: String,
    val originalName: String,
    val contentType: String,
    val size: Long
)

/**
 * 图片选择流程使用的可选上传参数。
 */
data class ImageUploadOptions(
    val purpose: FilePurpose? = null
)
