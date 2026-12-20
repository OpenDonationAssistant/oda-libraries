package io.github.opendonationassistant.events.files;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface FilesCommand {
  @Serdeable
  public static record CreateBucketCommand(@NotBlank String name) {}

  @Serdeable
  public static record CopyFileCommand(
    @NotNull @Valid MinioCoordinates source,
    @NotNull @Valid MinioCoordinates destination
  ) {}

  @Serdeable
  public static record MinioCoordinates(
    @NotBlank String bucketName,
    @NotBlank String fileName
  ) {}

  @Serdeable
  public static record UploadFileCommand(
    @NotBlank String recipientId,
    @NotNull byte[] content,
    @NotBlank String filename
  ) {}
}
