package com.example.motorcycle.service;

import com.example.motorcycle.config.MqttConfig;
import com.example.motorcycle.dto.VehicleDataDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivemq.client.mqtt.MqttClient;
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient;
import com.hivemq.client.mqtt.mqtt3.Mqtt3Client;
import com.hivemq.client.mqtt.mqtt3.message.connect.Mqtt3Connect;
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class MqttService {

    private static final Logger logger = LoggerFactory.getLogger(MqttService.class);

    private final MqttConfig mqttConfig;
    private final ObjectMapper objectMapper;
    private final VehicleDataService vehicleDataService;
    
    private Mqtt3AsyncClient client;

    @Autowired
    public MqttService(MqttConfig mqttConfig, ObjectMapper objectMapper, VehicleDataService vehicleDataService) {
        this.mqttConfig = mqttConfig;
        this.objectMapper = objectMapper;
        this.vehicleDataService = vehicleDataService;
    }

    @PostConstruct
    public void init() {
        try {
            client = MqttClient.builder()
                    .useMqttVersion3()
                    .identifier(mqttConfig.getClientId())
                    .serverHost(mqttConfig.getBroker().replace("tcp://", "").split(":")[0])
                    .serverPort(Integer.parseInt(mqttConfig.getBroker().split(":")[2]))
                    .buildAsync();

            client.connectWith()
                    .simpleAuth()
                    .username(mqttConfig.getUsername())
                    .password(mqttConfig.getPassword().getBytes())
                    .applySimpleAuth()
                    .send()
                    .whenComplete((connAck, throwable) -> {
                        if (throwable != null) {
                            logger.warn("MQTT连接失败，将使用本地数据模拟: {}", throwable.getMessage());
                        } else {
                            logger.info("MQTT连接成功");
                            subscribe();
                        }
                    });
        } catch (Exception e) {
            logger.warn("MQTT客户端初始化失败，将使用本地数据模拟: {}", e.getMessage());
        }
    }

    private void subscribe() {
        client.subscribeWith()
                .topicFilter(mqttConfig.getTopic())
                .callback(this::handleMessage)
                .send()
                .whenComplete((subAck, throwable) -> {
                    if (throwable != null) {
                        logger.error("订阅失败: {}", throwable.getMessage());
                    } else {
                        logger.info("成功订阅主题: {}", mqttConfig.getTopic());
                    }
                });
    }

    private void handleMessage(Mqtt3Publish publish) {
        try {
            String payload = new String(publish.getPayloadAsBytes());
            VehicleDataDTO dto = objectMapper.readValue(payload, VehicleDataDTO.class);
            vehicleDataService.processVehicleData(dto);
            logger.debug("收到MQTT消息: {}", payload);
        } catch (Exception e) {
            logger.error("处理MQTT消息失败: {}", e.getMessage());
        }
    }

    public void publish(VehicleDataDTO dto) {
        if (client != null && client.getState().isConnected()) {
            try {
                String payload = objectMapper.writeValueAsString(dto);
                client.publishWith()
                        .topic(mqttConfig.getTopic())
                        .payload(payload.getBytes())
                        .send()
                        .whenComplete((publish, throwable) -> {
                            if (throwable != null) {
                                logger.error("发布消息失败: {}", throwable.getMessage());
                            }
                        });
            } catch (Exception e) {
                logger.error("序列化消息失败: {}", e.getMessage());
            }
        }
    }

    @PreDestroy
    public void destroy() {
        if (client != null) {
            client.disconnect().whenComplete((void1, throwable) -> 
                logger.info("MQTT客户端已断开连接"));
        }
    }
}
