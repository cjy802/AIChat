package com.example.springai.Service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springai.Dao.ReservationDao;
import com.example.springai.Service.iReservationService;
import com.example.springai.entity.LessonReservation;
import org.springframework.stereotype.Service;

@Service
public class ReservationService extends ServiceImpl<ReservationDao, LessonReservation> implements iReservationService {
}
