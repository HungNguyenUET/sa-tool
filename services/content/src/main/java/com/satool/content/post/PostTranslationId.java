package com.satool.content.post;

import java.io.Serializable;
import java.util.UUID;

public record PostTranslationId(UUID post, String locale) implements Serializable {
}
