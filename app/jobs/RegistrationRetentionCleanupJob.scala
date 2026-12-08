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

import jobs.SchedulingActor.RegistrationRetentionCleanup
import org.apache.pekko.actor.ActorSystem
import play.api.Configuration
import services.RegistrationRetentionCleanupService

import javax.inject.{Inject, Singleton}

@Singleton
class RegistrationRetentionCleanupJob @Inject()(
                                                 val config: Configuration,
                                                 cleanupService: RegistrationRetentionCleanupService
                                               ) extends ScheduledJob {
  override val jobName = "registration-retention-cleanup-job"
  override val actorSystem: ActorSystem = ActorSystem(jobName)
  override val scheduledMessage: RegistrationRetentionCleanup =
    RegistrationRetentionCleanup(cleanupService)

  schedule
}
