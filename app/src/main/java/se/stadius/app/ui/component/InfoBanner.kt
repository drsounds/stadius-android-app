package se.stadius.app.ui.component

import android.media.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.stadius.app.R

enum class InfoType {
    ERROR, SUCCESS, WARNING, INFO
}

fun getInfoColorResource(type: InfoType) : Int {
    if (type == InfoType.ERROR) {
        return R.color.error
    }
    if (type == InfoType.WARNING) {
         return R.color.warning
    }
    if (type == InfoType.INFO) {
        return R.color.info
    }
    if (type== InfoType.SUCCESS) {
        return R.color.success
    }
    return R.color.info;
}

@Composable
fun InfoBanner(
    type: InfoType,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .background(
                colorResource(id = getInfoColorResource(type))
            )
    ) {
            Text(text, modifier=Modifier.padding(8.dp))
        }
}

@Composable
@Preview
fun InfoBannerPreview() {
    InfoBanner(InfoType.ERROR, "test")
}