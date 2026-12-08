/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package services

import config.RegistrationRetentionCleanupConfig
import jobs.{LockResponse, MongoLocked, ScheduledService, UnlockingFailed}
import repositories.{CorporationTaxRegistrationMongoRepository, Repositories}
import uk.gov.hmrc.mongo.TimestampSupport
import uk.gov.hmrc.mongo.lock.ScheduledLockService
import utils.Logging

import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.control.NonFatal

@Singleton
class RegistrationRetentionCleanupServiceImpl @Inject()(
                                                         repository: CorporationTaxRegistrationMongoRepository,
                                                         repositories: Repositories,
                                                         cleanupConfig: RegistrationRetentionCleanupConfig,
                                                         timestampSupport: TimestampSupport
                                                       )(implicit ec: ExecutionContext)
  extends RegistrationRetentionCleanupService {

  override protected def now: Instant = Instant.now()

  private lazy val lockKeeper = ScheduledLockService(
    repositories.lockRepository,
    "registration-retention-cleanup-job-lock",
    timestampSupport,
    cleanupConfig.lockRefreshInterval
  )

  override protected def clean(cutoff: Instant): Future[Long] =
    repository.cleanupInactiveRegistrations(
      cutoff = cutoff,
      deletionLimit = cleanupConfig.deletionLimit,
      batchSize = cleanupConfig.batchSize,
      dryRun = cleanupConfig.dryRun
    )

  override def invoke(implicit ec: ExecutionContext): Future[Either[Long, LockResponse]] =
    lockKeeper.withLock(runCleanup()).map {
      case None =>
        logger.info("[registrationRetentionCleanup] Skipping invocation; another scheduled run owns the lock")
        Right(MongoLocked)
      case Some(count) =>
        Left(count)
    }.recover {
      case NonFatal(e) =>
        logger.error("[registrationRetentionCleanup] Cleanup failed", e)
        Right(UnlockingFailed)
    }

  private def runCleanup(): Future[Long] = {
    val cutoff = now.minus(180, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS)
    logger.info(
      s"[registrationRetentionCleanup] Starting ${if (cleanupConfig.dryRun) "dry run" else "deletion"}; " +
        s"cutoff=$cutoff, batchSize=${cleanupConfig.batchSize}, deletionLimit=${cleanupConfig.deletionLimit}"
    )
    clean(cutoff).map { count =>
      if (cleanupConfig.dryRun)
        logger.info(s"[registrationRetentionCleanup] Dry run completed; eligible registrations: $count")
      else
        logger.info(s"[registrationRetentionCleanup] Cleanup completed; deleted registrations: $count")
      count
    }
  }
}

trait RegistrationRetentionCleanupService
  extends ScheduledService[Either[Long, LockResponse]]
    with Logging {

  protected def now: Instant
  protected def clean(cutoff: Instant): Future[Long]
}
