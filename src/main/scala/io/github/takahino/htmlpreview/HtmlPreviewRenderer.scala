package io.github.takahino.htmlpreview

import gitbucket.core.plugin.{DefaultRenderer, Renderer, RenderRequest}
import play.twirl.api.Html

class HtmlPreviewRenderer extends Renderer {
  override def render(request: RenderRequest): Html = {
    if (request.repository.repository.options.safeMode) {
      // safeMode有効時はコア標準の生ソース表示にフォールバックする。
      // リポジトリ管理者が既に「危険なレンダリングを抑止したい」と
      // 意思表示している設定なので、プラグイン独自の除外設定は設けない。
      DefaultRenderer.render(request)
    } else {
      html.preview.render(request.repository, request.branch, request.filePath, request.context)
    }
  }
}
