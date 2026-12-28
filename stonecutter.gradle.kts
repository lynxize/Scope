plugins {
    id("dev.kikugie.stonecutter")
	kotlin("jvm") apply false
}
stonecutter active "26.4-fabric"

stonecutter parameters {
	val (version, loader) = current.project.split('-', limit = 2)
	constants.match(loader, "fabric", "neoforge")

	replacements.string(current.parsed < "26") {
		replace("GuiGraphicsExtractor", "GuiGraphics")
		replace("extractCameraOverlays", "renderCameraOverlays")
		replace("extractTextureOverlay", "renderTextureOverlay")
	}
	replacements.string(current.parsed < "1.21.11") {
		replace("Identifier", "ResourceLocation")
	}
}