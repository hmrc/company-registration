
import sbt.*

object AppDependencies {

  import play.core.PlayVersion
  import play.sbt.PlayImport.*

  private val playVersion              = "-play-30"
  private val bootstrapPlayVersion     = "10.7.1"
  private val domainVersion            = s"9.0.0"
  private val scalaTestVersion         = "3.2.19"
  private val scalatestPlusPlayVersion = "7.0.1"
  private val pekkoQuartzVersion       = "1.3.0-pekko-1.1.x"
  private val catsVersion              = "2.13.0"
  private val wiremockVersion          = "3.13.0"
  private val hmrcMongoVersion         = "2.12.0"
  private val flexmarkVersion          = "0.64.8"
  private val pekkoVersion             = "1.7.1"

  val compile: Seq[ModuleID] = Seq(
    ws,
    "io.github.samueleresca" %% "pekko-quartz-scheduler"         % pekkoQuartzVersion,
    "uk.gov.hmrc"            %% s"bootstrap-backend$playVersion" % bootstrapPlayVersion,
    "uk.gov.hmrc"            %% "domain-play-30"                 % domainVersion,
    "org.typelevel"          %% "cats-core"                      % catsVersion,
    "uk.gov.hmrc.mongo"      %% s"hmrc-mongo$playVersion"        % hmrcMongoVersion,
    "org.apache.pekko"       %% "pekko-protobuf-v3"              % pekkoVersion,
    "org.apache.pekko"       %% "pekko-serialization-jackson"    % pekkoVersion,
    "org.apache.pekko"       %% "pekko-stream"                   % pekkoVersion,
    "org.apache.pekko"       %% "pekko-actor"                    % pekkoVersion,
    "org.apache.pekko"       %% "pekko-actor-typed"              % pekkoVersion,
    "org.apache.pekko"       %% "pekko-slf4j"                    % pekkoVersion
  )

  val test: Seq[ModuleID] = Seq(
    "uk.gov.hmrc"            %% s"bootstrap-test$playVersion"  % bootstrapPlayVersion     % Test,
    "uk.gov.hmrc.mongo"      %% s"hmrc-mongo-test$playVersion" % hmrcMongoVersion         % Test,
    "org.scalatest"          %% "scalatest"                    % scalaTestVersion         % Test,
    "org.scalatestplus.play" %% "scalatestplus-play"           % scalatestPlusPlayVersion % Test,
    "com.vladsch.flexmark"    % "flexmark-all"                 % flexmarkVersion          % Test,
    "org.playframework"      %% "play-test"                    % PlayVersion.current      % Test,
    "org.scalatestplus"      %% "mockito-4-5"                  % "3.2.12.0"               % Test,
    "org.scalatestplus"      %% "scalacheck-1-17"              % "3.2.18.0"               % Test,
    "org.wiremock"            % "wiremock-standalone"          % wiremockVersion          % Test,
    "org.apache.pekko"       %% "pekko-protobuf-v3"              % pekkoVersion           % Test,
    "org.apache.pekko"       %% "pekko-serialization-jackson"    % pekkoVersion           % Test,
    "org.apache.pekko"       %% "pekko-stream"                   % pekkoVersion           % Test,
    "org.apache.pekko"       %% "pekko-actor"                    % pekkoVersion           % Test,
    "org.apache.pekko"       %% "pekko-actor-typed"              % pekkoVersion           % Test,
    "org.apache.pekko"       %% "pekko-slf4j"                    % pekkoVersion           % Test
  )

  val dependencyOverrides: Seq[ModuleID] = Seq(
    "com.mchange"                % "mchange-commons-java" % "0.6.1",
    "com.mchange"                % "c3p0"                 % "0.14.2"
  )

  def apply(): Seq[sbt.ModuleID] = compile ++ test
}
