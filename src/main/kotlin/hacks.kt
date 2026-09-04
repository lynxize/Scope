// well this is moderately awful
// this does seem to be the least jank way to get TextColor "working" on old versions
// without a lot of changes elsewhere. I really don't like this though

//? if <26 {
/*package net.minecraft.network.chat

import net.minecraft.ChatFormatting

object TextColor {
	val GREEN get() = ChatFormatting.GREEN.color!!
	val AQUA get() = ChatFormatting.AQUA.color!!
	val RED get() = ChatFormatting.RED.color!!
	val GOLD get() = ChatFormatting.GOLD.color!!
	val LIGHT_PURPLE get() = ChatFormatting.LIGHT_PURPLE.color!!
	val GRAY get() = ChatFormatting.GRAY.color!!
	val BLACK get() = ChatFormatting.BLACK.color!!
}
*///?}
