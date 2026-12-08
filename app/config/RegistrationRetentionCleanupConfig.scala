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

import play.api.Configuration

import javax.inject.{Inject, Singleton}
import scala.concurrent.duration.{DurationInt, FiniteDuration}

@Singleton
class RegistrationRetentionCleanupConfig @Inject()(configuration: Configuration) {
  private val prefix = "features.registration-retention-cleanup"

  val batchSize: Int =
    configuration.getOptional[Int](s"$prefix.batch-size").getOrElse(1000)

  val deletionLimit: Int =
    configuration.getOptional[Int](s"$prefix.deletion-limit").getOrElse(10000)

  val dryRun: Boolean =
    configuration.getOptional[Boolean](s"$prefix.dry-run").getOrElse(true)

  val lockRefreshInterval: FiniteDuration =
    configuration.getOptional[FiniteDuration](
      "schedules.registration-retention-cleanup-job.lock-refresh-interval"
    ).getOrElse(30.minutes)

  require(batchSize > 0, "batch-size must be positive")
  require(deletionLimit > 0, "deletion-limit must be positive")
  require(
    lockRefreshInterval > scala.concurrent.duration.Duration.Zero,
    "lock-refresh-interval must be positive"
  )
}
