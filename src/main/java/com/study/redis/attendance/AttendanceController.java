package com.study.redis.attendance;

import com.study.redis.attendance.response.AttendanceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/{userId}")
    public AttendanceResponse checkAttendance(@PathVariable long userId) {
        return new AttendanceResponse(attendanceService.check(userId));
    }
}
