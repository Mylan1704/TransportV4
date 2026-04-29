package com.transport.service;

import com.transport.repository.BusRepository;
import com.transport.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatsService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BusRepository busRepository;

    public long countUsers() { return userRepository.count(); }
    public long countBuses() { return busRepository.count(); }
    public long countLyceens() { return userRepository.countUsersByRole("ROLE_LYCEEN"); }
}
