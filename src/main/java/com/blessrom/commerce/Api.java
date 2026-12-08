package com.blessrom.commerce;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;
import java.util.*;
public final class Api {
    private Api() {}
    @RegisterForReflection
    public record Category(@NotBlank @Size(max=100) String name,
        @NotBlank @Size(max=100) @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
        UUID parentId,@Size(max=500) String description,@Min(0) Integer displayOrder,Boolean active) {
        public Category(String name,String slug){this(name,slug,null,"",0,true);}
    }
    public record Collection(@NotBlank @Size(max=120) String name,
        @NotBlank @Size(max=120) @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
        @Size(max=500) String description,Instant startsAt,Instant endsAt,@Min(0) Integer displayOrder,Boolean active,
        Boolean featured,@Size(max=2000) @Pattern(regexp="https://[^\\s]+") String coverImageUrl) {}
    public record UpdateCollection(@Min(0) long version,@NotNull @Valid Collection collection) {}
    public record AttributeDefinition(@NotBlank @Size(max=40) @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") String code,
        @NotBlank @Size(max=80) String name,@NotBlank @Pattern(regexp="TEXT|SIZE|COLOR") String type,
        Boolean filterable,@Min(0) Integer displayOrder,Boolean active) {}
    public record AttributeOption(@NotBlank @Size(max=100) String value,@NotBlank @Size(max=100) String label,
        @Pattern(regexp="#[0-9A-Fa-f]{6}") String swatch,@Min(0) Integer displayOrder,Boolean active) {}
    @RegisterForReflection
    public record Variant(@Size(max=80) @Pattern(regexp="[A-Za-z0-9_-]*") String sku,
        @NotNull @Size(max=20) Map<@NotBlank @Size(max=40) String,@NotBlank @Size(max=100) String> attributes,
        @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal price, boolean enabled) {}
    @RegisterForReflection
    public record Draft(@NotBlank @Size(max=180) String name, @NotNull @Size(max=5000) String description,
        @NotNull UUID categoryId, @Size(max=2000) @Pattern(regexp="https://[^\\s]+") String imageUrl,
        @NotNull @Size(min=1,max=50) List<@NotNull @Valid Variant> variants,
        @Size(max=20) List<@NotNull UUID> collectionIds,
        @Size(max=20) List<@NotBlank @Size(max=60) String> tags) {
        public Draft { if(tags==null)tags=List.of(); }
        public Draft(String name,String description,UUID categoryId,String imageUrl,List<Variant> variants){this(name,description,categoryId,imageUrl,variants,List.of(),List.of());}
        public Draft(String name,String description,UUID categoryId,String imageUrl,List<Variant> variants,List<UUID> collectionIds){this(name,description,categoryId,imageUrl,variants,collectionIds,List.of());}
    }
    public record CreateProduct(@Size(max=120) @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") String slug,
        @NotNull @Valid Draft draft) {}
    public record UpdateDraft(@Min(0) long version, @NotNull @Valid Draft draft) {}
    public record Version(@Min(0) long version) {}
    public record OrderStatus(@Min(0) long version,
        @NotBlank @Pattern(regexp="PAYMENT_CONFIRMED|PREPARING|READY_TO_SHIP|SHIPPED|DELIVERED|CANCELLED") String status) {}
    public record Shipment(@Min(0) long version,
        @NotBlank @Size(max=120) String carrier,
        @NotBlank @Size(min=3,max=120) @Pattern(regexp="[A-Za-z0-9._/-]+") String trackingNumber,
        @NotNull @FutureOrPresent LocalDate estimatedDelivery,
        @Size(max=500) String notes) {}
    public record ReturnItem(@NotNull UUID variantId,@Min(1) @Max(100) int quantity) {}
    public record ReturnRequest(
        @NotBlank @Pattern(regexp="REFUND|EXCHANGE") String requestedResolution,
        @NotBlank @Size(min=10,max=1000) String reason,
        @NotNull @Size(min=1,max=50) List<@NotNull @Valid ReturnItem> items) {}
    public record ReturnAction(@Min(0) long version,
        @NotBlank @Pattern(regexp="APPROVED|REJECTED|RECEIVED|REFUNDED|EXCHANGED") String status,
        @NotBlank @Size(min=3,max=1000) String note,
        @Size(max=150) String reference,
        boolean restock) {}
    public record PaymentSubmission(
        @NotBlank @Pattern(regexp="YAPE|PLIN|BANK_TRANSFER|CASH_ON_DELIVERY") String method,
        @Size(max=100) String reference,
        @Size(max=30) String proofContentType,
        @Size(max=1048576) byte[] proof) {}
    public record PaymentReview(@Min(0) long paymentVersion,@Min(0) long orderVersion,
        @NotBlank @Pattern(regexp="APPROVED|REJECTED") String decision,
        @Size(max=300) String note) {}
    public record Adjustment(@Min(0) long version, @Min(-1000000) @Max(1000000) int delta,
        @NotBlank @Size(max=300) String reason) {}
    public record Rate(@NotBlank @Size(max=150) String departmentName,@NotBlank @Size(max=150) String provinceName,
        @NotBlank @Pattern(regexp="[0-9]{6}") String districtCode,@NotBlank @Size(max=150) String districtName,
        @NotNull @DecimalMin("0") @Digits(integer=8,fraction=2) BigDecimal amount, boolean active) {}
    public record UpdateRate(@Min(0) long version, @NotNull @Valid Rate rate) {}
    public record Promotion(@NotBlank @Size(max=150) String name,
        @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{3,40}") String code,
        @NotBlank @Pattern(regexp="PERCENT|FIXED") String discountType,
        @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal discountValue,
        @NotNull @DecimalMin("0") @Digits(integer=8,fraction=2) BigDecimal minimumSubtotal,
        @Min(1) Integer usageLimit,@NotNull Instant startsAt,@NotNull Instant endsAt,boolean active) {}
    public record UpdatePromotion(@Min(0) long version,@NotNull @Valid Promotion promotion) {}
    public record Quantity(@Min(1) @Max(100) int quantity, UUID mediaAssetId) {
        public Quantity(int quantity) { this(quantity,null); }
    }
    @RegisterForReflection
    public record AssistantTurn(
        @NotBlank @Pattern(regexp="user|assistant") String role,
        @NotBlank @Size(max=1200) String content) {}
    @RegisterForReflection
    public record AssistantRequest(
        @NotBlank @Size(max=800) String message,
        @Size(max=8) List<@NotNull @Valid AssistantTurn> history) {}
    public record CustomerProfile(@NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=100) String firstName,@NotBlank @Size(max=100) String lastName,
        @NotBlank @Pattern(regexp="[0-9+ ()-]{7,30}") String phone) {}
    public record CustomerAddress(@Min(0) long version,@NotBlank @Size(max=60) String label,
        @NotBlank @Size(max=150) String recipient,@NotBlank @Pattern(regexp="[0-9+ ()-]{7,30}") String phone,
        @NotBlank @Size(max=500) String address,@NotBlank @Pattern(regexp="[0-9]{6}") String districtCode,
        @NotBlank @Size(max=150) String districtName,boolean isDefault) {}
    @RegisterForReflection
    public record Checkout(@NotBlank @Size(max=150) String recipient, @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Pattern(regexp="[0-9+ ()-]{7,30}") String phone, @NotBlank @Size(max=500) String address,
        @NotBlank @Pattern(regexp="[0-9]{6}") String districtCode,
        @NotBlank @Pattern(regexp="[0-9a-f]{64}") String quoteFingerprint,
        @Size(max=40) @Pattern(regexp="[A-Za-z0-9_-]{3,40}") String couponCode) {
        public Checkout(String recipient,String email,String phone,String address,String districtCode,String quoteFingerprint){this(recipient,email,phone,address,districtCode,quoteFingerprint,null);}
    }
}

