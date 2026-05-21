package com.fyr.finapp.adapters.driven.persistence.jpa.mapper;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.SubscriptionEntity;
import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.subscription.Subscription;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.model.subscription.SubscriptionStatus;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.RecurringFrequency;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring")
public interface ISubscriptionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "amount", source = "amount.amount")
    @Mapping(target = "currency", source = "amount.currency.code")
    @Mapping(target = "frequency", source = "frequency")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToOffsetDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToOffsetDateTime")
    @Mapping(target = "deletedAt", source = "deletedAt", qualifiedByName = "instantToOffsetDateTime")
    void updateEntityFromDomain(Subscription domain, @MappingTarget SubscriptionEntity entity);

    default Subscription toDomain(SubscriptionEntity entity) {
        if (entity == null) return null;
        return Subscription.reconstruct(
                SubscriptionId.of(entity.getId().toString()),
                UserId.of(entity.getUser().getId().toString()),
                AccountId.of(entity.getAccount().getId().toString()),
                CategoryId.of(entity.getCategory().getId().toString()),
                entity.getName(),
                Money.of(entity.getAmount(), entity.getCurrency()),
                RecurringFrequency.fromString(entity.getFrequency()),
                entity.getNextDueDate(),
                entity.getLastPaidDate(),
                entity.getLastReminderForDueDate(),
                entity.getReminderDaysBefore(),
                entity.isAutoRenew(),
                SubscriptionStatus.fromString(entity.getStatus()),
                offsetDateTimeToInstant(entity.getCreatedAt()),
                offsetDateTimeToInstant(entity.getUpdatedAt()),
                offsetDateTimeToInstant(entity.getDeletedAt())
        );
    }

    @Named("instantToOffsetDateTime")
    default OffsetDateTime instantToOffsetDateTime(Instant value) {
        return value == null ? null : OffsetDateTime.ofInstant(value, ZoneOffset.UTC);
    }

    default Instant offsetDateTimeToInstant(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }
}
