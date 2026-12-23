/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

package io.github.muhamadsyafii.lytorbit.compose

import coil3.PlatformContext

/** Web bundle keys are fetchable URLs (for example Res.getUri("files/product.png")). */
internal actual fun bundleModel(context: PlatformContext, key: String): Any = absoluteBundleUrl(key)

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun absoluteBundleUrl(path: String): String = js("new URL(path, document.baseURI).href")
