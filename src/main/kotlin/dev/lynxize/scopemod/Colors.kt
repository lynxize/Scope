package dev.lynxize.scopemod

import net.minecraft.ChatFormatting
//? if >=26.2
import net.minecraft.network.chat.TextColor

// well this is moderately awful
// this does seem to work around the lack of TextColor on old versions
// without a lot of changes elsewhere. I really don't like this though
// todo: delete this and go back to plain TextColor on dropping <26.2 support
internal object Colors {
	//? if >=26.2 {
	val GREEN = TextColor.GREEN
	val AQUA = TextColor.AQUA
	val RED = TextColor.RED
	val GOLD = TextColor.GOLD
	val LIGHT_PURPLE = TextColor.LIGHT_PURPLE
	val GRAY = TextColor.GRAY
	val BLACK = TextColor.BLACK
	//? } else {
	/*val GREEN get() = ChatFormatting.GREEN.color!!
	val AQUA get() = ChatFormatting.AQUA.color!!
	val RED get() = ChatFormatting.RED.color!!
	val GOLD get() = ChatFormatting.GOLD.color!!
	val LIGHT_PURPLE get() = ChatFormatting.LIGHT_PURPLE.color!!
	val GRAY get() = ChatFormatting.GRAY.color!!
	val BLACK get() = ChatFormatting.BLACK.color!!
	*///?}
}
