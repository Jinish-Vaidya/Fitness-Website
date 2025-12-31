package com.fitness.activityservice.service;

import com.fitness.activityservice.ActivityRepository;
import com.fitness.activityservice.dto.ActivityRequest;
import com.fitness.activityservice.dto.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    private final KafkaTemplate<String,Activity> kafkaTemplate;

    @Value("${kafka.topic.name}")
    private String topicName;


    public ActivityResponse trackActivity(ActivityRequest request) {
        boolean isValidUser = userValidationService.validateUserId(request.getUserId());
        if (!isValidUser) {
            throw new RuntimeException("Invalid User ID: "+request.getUserId());
        }
        Activity activity = new Activity();
         activity.setUserId(request.getUserId());
         activity.setType(request.getType());
         activity.setDuration(request.getDuration());
         activity.setCaloriesBurned(request.getCaloriesBurned());
         activity.setStartTime(request.getStartTime());
         activity.setAdditionalMetrices(request.getAdditionalMetrices());

         Activity savedActivity = activityRepository.save(activity);

         try{
             kafkaTemplate.send(topicName,savedActivity.getUserId(),savedActivity);
         } catch (Exception e) {
             throw new RuntimeException(e);
         }
         return mapToResponse(savedActivity);
    }

    private ActivityResponse mapToResponse(Activity savedActivity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(savedActivity.getId());
        response.setUserId(savedActivity.getUserId());
        response.setType(savedActivity.getType());
        response.setDuration(savedActivity.getDuration());
        response.setCaloriesBurned(savedActivity.getCaloriesBurned());
        response.setStartTime(savedActivity.getStartTime());
        response.setAdditionalMetrices(savedActivity.getAdditionalMetrices());
        response.setCreatedAt(savedActivity.getCreatedAt());
        response.setUpdatedAt(savedActivity.getUpdatedAt());
        return response;
    }
}
