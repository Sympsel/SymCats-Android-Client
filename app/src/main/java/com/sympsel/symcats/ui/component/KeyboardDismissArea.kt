package com.sympsel.symcats.ui.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * 注册输入区域
 * - 注册后点击该区域不会隐藏软键盘
 */
private class KeyboardInputBoundsRegistry {
    // 将输入区域注册为一个个矩形范围
    private val boundsByInput = mutableMapOf<Any, Rect>()

    fun update(inputKey: Any, bounds: Rect) {
        boundsByInput[inputKey] = bounds
    }

    fun remove(inputKey: Any) {
        boundsByInput.remove(inputKey)
    }

    fun contains(position: Offset): Boolean =
        boundsByInput.values.any { it.contains(position) }
}

/**
 * CompositionLocal 把注册表从 KeyboardDismissArea 传给子树里所有输入框的 Modifier
 */
private val LocalKeyboardInputBoundsRegistry =
    staticCompositionLocalOf<KeyboardInputBoundsRegistry?> { null }

/**
 * 记录根容器在窗口中的位置，并进行偏移运算
 */
@Composable
fun KeyboardDismissArea(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val registry = remember { KeyboardInputBoundsRegistry() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var rootPositionInWindow by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                rootPositionInWindow = coordinates.positionInWindow()
            }
            .pointerInput(registry, rootPositionInWindow) {
                // 清焦点 + 隐藏键盘
                detectTapGestures { tapOffset ->
                    val tapPositionInWindow = rootPositionInWindow + tapOffset
                    if (!registry.contains(tapPositionInWindow)) {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                    }
                }
            }
    ) {
        CompositionLocalProvider(
            LocalKeyboardInputBoundsRegistry provides registry
        ) {
            content()
        }
    }
}

/**
 * Modifier 的拓展方法
 * - 让输入区域自己上报可点击区域
 */
fun Modifier.trackKeyboardInputBounds(): Modifier = composed {
    val registry = LocalKeyboardInputBoundsRegistry.current
    if (registry == null) {
        this
    } else {
        val inputKey = remember { Any() }
        DisposableEffect(registry, inputKey) {
            onDispose { registry.remove(inputKey) }
        }
        this.onGloballyPositioned { coordinates ->
            val size = coordinates.size
            registry.update(
                inputKey = inputKey,
                bounds = Rect(
                    offset = coordinates.positionInWindow(),
                    size = Size(
                        width = size.width.toFloat(),
                        height = size.height.toFloat()
                    )
                )
            )
        }
    }
}
