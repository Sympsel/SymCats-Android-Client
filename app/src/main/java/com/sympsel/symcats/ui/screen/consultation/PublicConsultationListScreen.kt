package com.sympsel.symcats.ui.screen.consultation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sympsel.symcats.model.Consultation
import com.sympsel.symcats.ui.component.SymTopBar
import com.sympsel.symcats.ui.presentation.displayDateTime
import com.sympsel.symcats.ui.theme.GlobalBackgroundColor
import com.sympsel.symcats.ui.theme.SymInk
import com.sympsel.symcats.ui.theme.SymSurface
import com.sympsel.symcats.ui.theme.SymTextSecondary

@Composable
fun PublicConsultationListScreen(
    consultations: List<Consultation>,
    onBack: () -> Unit,
    onConsultationClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackgroundColor)
    ) {
        SymTopBar(
            title = "公开问答",
            subtitle = "查看平台已回复的公开咨询",
            onBack = onBack
        )
        if (consultations.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "暂时没有公开问答",
                    color = SymTextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(consultations, key = { it.id }) { consultation ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                SymSurface,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                onConsultationClick(consultation.id)
                            }
                            .padding(13.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = consultation.category.label,
                                modifier = Modifier.weight(1f),
                                color = SymTextSecondary,
                                fontSize = 9.sp
                            )
                            Text(
                                text = consultation.lastReplyAt
                                    ?.displayDateTime()
                                    ?: consultation.updatedAt.displayDateTime(),
                                color = SymTextSecondary,
                                fontSize = 9.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Text(
                            text = consultation.subject,
                            color = SymInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = consultation.content,
                            color = SymTextSecondary,
                            fontSize = 10.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${consultation.replies.size} 条公开回复",
                            color = SymTextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}
