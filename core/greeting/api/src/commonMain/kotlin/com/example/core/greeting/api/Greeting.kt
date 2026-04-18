/*
 * Sample API interface demonstrating an `api` module.
 *
 * API modules use `moduleApi { }` which enforces explicit API visibility -
 * every public declaration must have an explicit `public` modifier.
 *
 * This module is a KMP library (JVM + Android + iOS), so any platform app can depend on it.
 */
package com.example.core.greeting.api

/** Contract for a greeting provider. */
public interface Greeting {

    /** Returns a greeting message. */
    public fun greet(): String
}
