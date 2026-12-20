package io.github.opendonationassistant.events.history;

import io.github.opendonationassistant.commons.Amount;
import io.micronaut.serde.annotation.Serdeable;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

@Serdeable
@Schema(description = "Command to add a new history item")
public record AddHistoryItemCommand(
  @Nullable
  @Schema(description = "Payment ID from the source system")
  String paymentId,
  @Nullable @Schema(description = "Donor's nickname") String nickname,
  @NotNull @Schema(description = "Recipient ID (streamer/creator)") String recipientId,
  @NotNull @Valid @Schema(description = "Donation amount") Amount amount,
  @Nullable @Schema(description = "Message from the donor") String message,
  @Nullable @Schema(description = "Authorization timestamp")
  Instant authorizationTimestamp,
  @NotNull @Schema(description = "Source system name") String system,
  @Nullable
  @Schema(description = "External ID from the source system")
  String externalId,
  @Nullable @Schema(description = "Attached media files") List<@Valid Attachment> attachments,
  @Nullable @Schema(description = "Attached media links") List<String> links,
  @Nullable @Schema(description = "Target goals") List<@Valid TargetGoal> goals,
  @Nullable @Schema(description = "Reel results from social media")
  List<@Valid ReelResult> reelResults,
  @Nullable @Schema(description = "Action requests triggered by the donation")
  List<@Valid ActionRequest> actions,
  @Nullable @Valid @Schema(description = "Alert media URL") AlertMedia alertMedia,
  @Nullable @Valid @Schema(description = "Vote information") Vote vote,
  @Nullable @Schema(description = "Event type") String event,
  @Nullable @Schema(description = "Related item count") Integer count,
  @Nullable @Schema(description = "Boosty subscription level") Integer level,
  @Nullable
  @Schema(description = "Boosty subscription level name")
  String levelName,
  @Schema(description = "Whether to trigger an alert") boolean triggerAlert,
  @Schema(description = "Whether to trigger a reel") boolean triggerReel,
  @Schema(description = "Whether to trigger donation processing")
  boolean triggerDonaton,
  @Schema(description = "Whether to add to goal") boolean addToGoal,
  @Schema(description = "Whether to add to top") boolean addToTop
) {
  @Serdeable
  @Schema(description = "Media attachment")
  public record Attachment(@NotNull @Schema(description = "Attachment ID") String id) {}

  @Serdeable
  @Schema(description = "Reel result from social media")
  public record ReelResult(
    @NotNull @Schema(description = "Title of the reel") String title
  ) {}

  @Serdeable
  @Schema(description = "Target goal")
  public record TargetGoal(
    @NotNull @Schema(description = "Goal ID") String goalId,
    @NotNull @Schema(description = "Goal title") String goalTitle
  ) {}

  @Serdeable
  @Schema(description = "Action request triggered by donation")
  public record ActionRequest(
    @NotNull @Schema(description = "Action request ID") String id,
    @NotNull @Schema(description = "Action ID") String actionId,
    @NotNull @Schema(description = "Action name") String name,
    @NotNull @Schema(description = "Amount required for the action") Integer amount,
    @NotNull @Schema(description = "Action payload data") Map<String, Object> payload
  ) {}

  @Serdeable
  @Schema(description = "Alert media")
  public record AlertMedia(
    @NotNull @Schema(description = "Alert media URL") String url
  ) {}

  @Serdeable
  @Schema(description = "Vote information")
  public record Vote(
    @Nullable @Schema(description = "Vote ID") String id,
    @NotNull @Schema(description = "Vote name") String name,
    @NotNull @Schema(description = "Is this a new vote?") Boolean isNew
  ) {}
}
