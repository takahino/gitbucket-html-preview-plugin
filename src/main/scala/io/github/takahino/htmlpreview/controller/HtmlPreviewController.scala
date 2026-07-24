package io.github.takahino.htmlpreview.controller

import gitbucket.core.controller.ControllerBase
import gitbucket.core.service.{AccountService, RepositoryService}
import gitbucket.core.util.Directory.getRepositoryDir
import gitbucket.core.util.{JGitUtil, ReferrerAuthenticator}
import org.eclipse.jgit.api.Git

import scala.util.Using

class HtmlPreviewController extends ControllerBase with RepositoryService with AccountService with ReferrerAuthenticator {

  get("/:owner/:repository/html-preview/*")(referrersOnly { repository =>
    val (revision, path) = repository.splitPath(multiParams("splat").head)
    Using.resource(Git.open(getRepositoryDir(repository.owner, repository.name))) { git =>
      val revCommit = JGitUtil.getRevCommitFromId(git, git.getRepository.resolve(revision))
      getPathObjectId(git, path, revCommit) match {
        case Some(objectId) =>
          JGitUtil.getObjectLoaderFromId(git, objectId) { loader =>
            contentType = "text/html; charset=UTF-8"
            response.setHeader("X-Content-Type-Options", "nosniff")
            // iframeのsandbox属性を経由しないURL直アクセス時にも同じ保護を強制する。
            // allow-same-originは意図的に含めない — 含めるとプレビュー内スクリプトが
            // GitBucket本体と同一オリジン扱いになり、セッションCookie等にアクセスできてしまう。
            response.setHeader("Content-Security-Policy", "sandbox allow-scripts")
            response.setContentLength(loader.getSize.toInt)
            loader.copyTo(response.outputStream)
          }
        case None =>
          NotFound()
      }
    }
  })
}
