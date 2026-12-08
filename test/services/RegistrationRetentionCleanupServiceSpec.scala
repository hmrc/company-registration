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
import jobs.UnlockingFailed
import org.mockito.ArgumentMatchers.{any, anyBoolean, anyInt, anyString}
import org.mockito.Mockito._
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.play.PlaySpec
import play.api.Configuration
import play.api.test.Helpers._
import repositories.{CorporationTaxRegistrationMongoRepository, Repositories}
import uk.gov.hmrc.mongo.TimestampSupport
import uk.gov.hmrc.mongo.lock.{Lock, LockRepository}
import utils.LogCapturingHelper

import java.time.Instant
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

class RegistrationRetentionCleanupServiceSpec
  extends PlaySpec
    with MockitoSugar
    with LogCapturingHelper {

  "RegistrationRetentionCleanupService" must {
    "log repository failures and return an explicit failure response" in {
      val repository = mock[CorporationTaxRegistrationMongoRepository]
      val repositories = mock[Repositories]
      val lockRepository = mock[LockRepository]
      val timestampSupport = mock[TimestampSupport]
      val referenceTime = Instant.now()
      val lock = Lock(
        "registration-retention-cleanup-job-lock",
        "owner",
        referenceTime.minusSeconds(3600),
        referenceTime.plusSeconds(1800)
      )
      val failure = new RuntimeException("cleanup repository failed")
      val config = new RegistrationRetentionCleanupConfig(Configuration(
        "features.registration-retention-cleanup.dry-run" -> false
      ))

      when(repositories.lockRepository).thenReturn(lockRepository)
      when(timestampSupport.timestamp()).thenReturn(referenceTime)
      when(lockRepository.refreshExpiry(anyString(), anyString(), any[scala.concurrent.duration.Duration]))
        .thenReturn(Future.successful(false))
      when(lockRepository.takeLock(anyString(), anyString(), any[scala.concurrent.duration.Duration]))
        .thenReturn(Future.successful(Some(lock)))
      when(lockRepository.releaseLock(anyString(), anyString())).thenReturn(Future.successful(()))
      when(repository.cleanupInactiveRegistrations(
        any[Instant],
        anyInt(),
        anyInt(),
        anyBoolean()
      )).thenReturn(Future.failed(failure))

      val service = new RegistrationRetentionCleanupServiceImpl(
        repository,
        repositories,
        config,
        timestampSupport
      ) {
        override protected def now: Instant = referenceTime
      }

      withCaptureOfLoggingFrom(service.logger) { logs =>
        await(service.invoke) mustBe Right(UnlockingFailed)
        logs.exists(_.getFormattedMessage.contains("Cleanup failed")) mustBe true
        logs.exists(log =>
          log.getFormattedMessage.contains("Cleanup failed") &&
            Option(log.getThrowableProxy).exists(_.getMessage == failure.getMessage)
        ) mustBe true
      }
    }
  }
}
