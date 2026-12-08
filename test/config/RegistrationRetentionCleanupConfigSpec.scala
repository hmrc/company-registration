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

package config

import org.scalatestplus.play.PlaySpec
import com.typesafe.config.ConfigFactory
import play.api.Configuration

import scala.concurrent.duration._

class RegistrationRetentionCleanupConfigSpec extends PlaySpec {
  "RegistrationRetentionCleanupConfig" must {
    "default to a safe dry-run with bounded batching and a matching lock interval" in {
      val config = new RegistrationRetentionCleanupConfig(Configuration.empty)

      config.batchSize mustBe 1000
      config.deletionLimit mustBe 10000
      config.dryRun mustBe true
      config.lockRefreshInterval mustBe 30.minutes
    }

    "read cleanup limits and dry-run mode from configuration" in {
      val config = new RegistrationRetentionCleanupConfig(Configuration(
        "features.registration-retention-cleanup.batch-size" -> 50,
        "features.registration-retention-cleanup.deletion-limit" -> 250,
        "features.registration-retention-cleanup.dry-run" -> false,
        "schedules.registration-retention-cleanup-job.lock-refresh-interval" -> "10.minutes"
      ))

      config.batchSize mustBe 50
      config.deletionLimit mustBe 250
      config.dryRun mustBe false
      config.lockRefreshInterval mustBe 10.minutes
    }

    "reject non-positive limits and batch sizes" in {
      intercept[IllegalArgumentException] {
        new RegistrationRetentionCleanupConfig(Configuration(
          "features.registration-retention-cleanup.batch-size" -> 0
        ))
      }

      intercept[IllegalArgumentException] {
        new RegistrationRetentionCleanupConfig(Configuration(
          "features.registration-retention-cleanup.deletion-limit" -> -1
        ))
      }
    }

    "keep the scheduled job disabled in the application configuration" in {
      Configuration(ConfigFactory.load()).get[Boolean]("schedules.registration-retention-cleanup-job.enabled") mustBe false
    }
  }
}
