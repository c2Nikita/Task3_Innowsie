    package org.example.task3.exception;

    public class CustomException extends Exception{

        public CustomException() {
            super();
        }
        public CustomException(String message) {
            super(message);
        }

        public CustomException(String message, Throwable reason) {
            super(message, reason);
        }

        public CustomException(Throwable reason) {
            super(reason);
        }
    }
