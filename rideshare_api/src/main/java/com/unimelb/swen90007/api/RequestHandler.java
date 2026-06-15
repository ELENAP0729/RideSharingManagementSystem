package com.unimelb.swen90007.api;

@FunctionalInterface
interface RequestHandler {
    ResponseEntity handle();
}
