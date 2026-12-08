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

package jobs

import org.mockito.ArgumentMatchers.{any, anyString}
import org.mockito.Mockito._
import org.scalatestplus.mockito.MockitoSugar
import org.scalatestplus.play.PlaySpec
import uk.gov.hmrc.mongo.TimestampSupport
import uk.gov.hmrc.mongo.lock.{Lock, LockRepository, ScheduledLockService}

import java.time.Instant
import java.time.temporal.ChronoUnit
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration._
import scala.concurrent.{Await, Future, Promise}

class RegistrationRetentionCleanupLockSpec extends PlaySpec with MockitoSugar {
  "ScheduledLockService" must {
    "refresh an in-progress cleanup lock and skip an overlapping invocation" in {
      val lockRepository = mock[LockRepository]
      val timestampSupport = mock[TimestampSupport]
      val interval = 30.minutes
      val now = Instant.now()
      val lock = Lock(
        "registration-retention-cleanup-job-lock",
        "owner",
        now.minus(1, ChronoUnit.HOURS), now.plus(30, ChronoUnit.MINUTES))
      val firstCleanup = Promise[Int]()
      var secondCleanupStarted = false

      when(timestampSupport.timestamp()).thenReturn(now)
      when(lockRepository.refreshExpiry(anyString(), anyString(), any[Duration]))
        .thenReturn(Future.successful(false), Future.successful(true))
      when(lockRepository.takeLock(anyString(), anyString(), any[Duration]))
        .thenReturn(Future.successful(Some(lock)))
      when(lockRepository.releaseLock(anyString(), anyString())).thenReturn(Future.successful(()))

      val lockService = ScheduledLockService(
        lockRepository,
        "registration-retention-cleanup-job-lock",
        timestampSupport,
        interval
      )

      val firstRun = lockService.withLock(firstCleanup.future)
      val secondRun = lockService.withLock {
        secondCleanupStarted = true
        Future.successful(2)
      }

      Await.result(secondRun, 5.seconds) mustBe None
      secondCleanupStarted mustBe false
      verify(lockRepository, times(1)).takeLock(anyString(), anyString(), any[Duration])

      firstCleanup.success(1)
      Await.result(firstRun, 5.seconds) mustBe Some(1)
    }
  }
}
