/** Выбор картинки канала подходящего размера. */
package app.karaoketv.youtube

import org.schabi.newpipe.extractor.Image

private const val ENOUGH_HEIGHT = 80

/** Берёт самую маленькую картинку, которой хватает для списка, иначе самую большую из доступных. */
fun avatarUrl(avatars: List<Image>): String? {
    val avatar = avatars.filter { it.height >= ENOUGH_HEIGHT }.minByOrNull(Image::getHeight)
        ?: avatars.maxByOrNull(Image::getHeight)
    return avatar?.url
}
