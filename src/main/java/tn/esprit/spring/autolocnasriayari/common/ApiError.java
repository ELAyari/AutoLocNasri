package tn.esprit.spring.autolocnasriayari.common;

public record ApiError(int status, String error, String message) {
}
