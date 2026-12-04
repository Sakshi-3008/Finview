package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.ApplicationSettingEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationSettingRepository extends MongoRepository<ApplicationSettingEntity, String> {

    Optional<ApplicationSettingEntity> findBySettingKey(String settingKey);
}
