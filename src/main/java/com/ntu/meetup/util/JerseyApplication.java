package com.ntu.meetup.util;

import com.ntu.meetup.api.AdminResource;
import com.ntu.meetup.api.BookingResource;
import com.ntu.meetup.api.EventResource;
import com.ntu.meetup.api.RatingResource;
import com.ntu.meetup.api.StudentResource;
import com.ntu.meetup.exception.mappers.DuplicateBookingExceptionMapper;
import com.ntu.meetup.exception.mappers.EventFullExceptionMapper;
import com.ntu.meetup.exception.mappers.EventNotFoundExceptionMapper;
import com.ntu.meetup.exception.mappers.StudentNotFoundExceptionMapper;
import com.ntu.meetup.exception.mappers.UnauthorisedActionExceptionMapper;
import com.ntu.meetup.filter.AuthenticationFilter;
import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/")
public class JerseyApplication extends ResourceConfig {

    public JerseyApplication() {
        register(StudentResource.class);
        register(EventResource.class);
        register(BookingResource.class);
        register(RatingResource.class);
        register(AdminResource.class);

        register(AuthenticationFilter.class);

        register(EventNotFoundExceptionMapper.class);
        register(StudentNotFoundExceptionMapper.class);
        register(EventFullExceptionMapper.class);
        register(DuplicateBookingExceptionMapper.class);
        register(UnauthorisedActionExceptionMapper.class);
    }
}
