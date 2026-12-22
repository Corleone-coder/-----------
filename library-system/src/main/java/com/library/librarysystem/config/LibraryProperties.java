package com.library.librarysystem.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "library")
public class LibraryProperties {

    private Borrow borrow = new Borrow();
    private Renew renew = new Renew();
    private Reservation reservation = new Reservation();

    @Getter
    @Setter
    public static class Borrow {
        private int days = 30;
        private int maxCount = 5;
    }

    @Getter
    @Setter
    public static class Renew {
        private int times = 2;
        private int days = 15;
    }

    @Getter
    @Setter
    public static class Reservation {
        private int keepDays = 3;
        private boolean enabled = true;
    }
}
