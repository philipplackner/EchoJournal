package com.plcoding.echojournal.echos.presentation.echos.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.substring
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.plcoding.echojournal.R
import com.plcoding.echojournal.core.presentation.designsystem.theme.EchoJournalTheme

@Composable
fun EchoExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    collapsedMaxLine: Int = 3
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isClickable by remember { mutableStateOf(false) }
    var lastCharacterIndex by remember { mutableIntStateOf(0) }
    var collapsedHeight by remember { mutableIntStateOf(0) }
    var expandedHeight by remember { mutableIntStateOf(0) }
    var showTruncatedText by remember { mutableStateOf(true) }
    
    val showMoreText = stringResource(R.string.show_more)
    val density = LocalDensity.current

    val animatedHeight by animateIntAsState(
        targetValue = if (isExpanded) expandedHeight else collapsedHeight,
        animationSpec = tween(durationMillis = 350),
        label = "height",
        finishedListener = { finalHeight ->
            if (!isExpanded && finalHeight == collapsedHeight) {
                showTruncatedText = true
            }
        }
    )

    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            showTruncatedText = false
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val textToShow = remember(text, isClickable, showTruncatedText) {
        buildAnnotatedString {
            when {
                isClickable && showTruncatedText -> {
                    val adjustedText = text
                        .substring(
                            startIndex = 0,
                            endIndex = lastCharacterIndex
                        )
                        .dropLast(showMoreText.length + 3)
                        .dropLastWhile {
                            Character.isWhitespace(it) || it == '.'
                        }
                    append(adjustedText)
                    append("...")

                    withStyle(
                        style = SpanStyle(
                            color = primary,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(showMoreText)
                    }
                }
                else -> append(text)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (collapsedHeight > 0 && expandedHeight > 0) {
                    Modifier.heightIn(max = with(density) { animatedHeight.toDp() })
                } else {
                    Modifier
                }
            )
            .clipToBounds()
            .clickable(
                enabled = isClickable,
                interactionSource = null,
                indication = null
            ) {
                isExpanded = !isExpanded
            }
    ) {
        Text(
            text = textToShow,
            maxLines = Int.MAX_VALUE,
            onTextLayout = { result ->
                val trueHeight = result.multiParagraph.height.toInt()
                
                if (result.lineCount >= collapsedMaxLine && collapsedHeight == 0) {
                    collapsedHeight = result.getLineBottom(collapsedMaxLine - 1).toInt()
                }
                
                if (!showTruncatedText && trueHeight > collapsedHeight && trueHeight > expandedHeight) {
                    expandedHeight = trueHeight
                }
                
                if (result.lineCount > collapsedMaxLine) {
                    isClickable = true
                    lastCharacterIndex = result.getLineEnd(lineIndex = collapsedMaxLine - 1)
                }
            }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
private fun EchoExpandableTextPreview() {
    EchoJournalTheme {
        EchoExpandableText(
            text = buildString {
                repeat(100) {
                    append("Hello ")
                }
            }
        )
    }
}
