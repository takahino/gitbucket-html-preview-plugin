import gitbucket.core.plugin.Renderer
import io.github.gitbucket.solidbase.model.Version
import io.github.takahino.htmlpreview.HtmlPreviewRenderer
import io.github.takahino.htmlpreview.controller.HtmlPreviewController

class Plugin extends gitbucket.core.plugin.Plugin {
  override val pluginId: String = "html-preview"
  override val pluginName: String = "HTML Preview Plugin"
  override val description: String = "Renders HTML files directly in the repository file viewer."
  override val versions: Seq[Version] = Seq(new Version("1.0.0"))

  private val htmlRenderer = new HtmlPreviewRenderer()

  override val renderers: Seq[(String, Renderer)] = Seq(
    "html" -> htmlRenderer,
    "htm" -> htmlRenderer
  )

  override val controllers: Seq[(String, HtmlPreviewController)] = Seq(
    "/*" -> new HtmlPreviewController()
  )
}
