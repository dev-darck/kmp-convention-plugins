/*
 * Sample implementation demonstrating an `impl` module.
 *
 * Implementation modules use `moduleImpl { }` - no explicit API enforcement,
 * and they can add features like `logger()`, `tests { unit() }`, etc.
 *
 * The `impl` module depends on its corresponding `api` module to implement the interface.
 */
package com.example.core.greeting.impl

import co.touchlab.kermit.Logger
import com.example.core.greeting.api.Greeting

/** Default [Greeting] implementation. */
class GreetingImpl : Greeting {
    private val logger = Logger.withTag("GreetingImpl")

    override fun greet(): String {
        logger.i { "Producing greeting from shared code" }
        return "Hello from KMP convention plugins!"
    }
}
