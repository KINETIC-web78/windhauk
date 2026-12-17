package dev.windhauk.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.windhauk.data.Store
import dev.windhauk.notify.Notifications
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type

@Composable
fun SettingsScreen(store: Store, onMenu: () -> Unit) {
    val context = LocalContext.current
    var groq by remember { mutableStateOf(store.groqKey) }
    var openRouter by remember { mutableStateOf(store.openRouterKey) }
    var image by remember { mutableStateOf(store.imageKey) }
    var model by remember { mutableStateOf(store.modelName()) }
    var provider by remember { mutableStateOf(store.provider) }
    var saved by remember { mutableStateOf(false) }
    var facts by remember { mutableStateOf(store.memory()) }
    var notifyReply by remember { mutableStateOf(store.readText("notify_reply") != "0") }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Parametres", color = Ink, fontSize = Type.title, fontWeight = FontWeight.Light)
            GlassSurface(Modifier.clickable(onClick = onMenu), RoundedCornerShape(Radius.control)) {
                Text(
                    "Menu",
                    color = Ink,
                    fontSize = Type.caption,
                    modifier = Modifier.padding(horizontal = Space.m, vertical = 10.dp)
                )
            }
        }

        Spacer(Modifier.height(Space.l))

        Text("Fournisseur du chat", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.xs))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            listOf("groq", "openrouter").forEach { item ->
                GlassSurface(
                    Modifier.clickable { provider = item },
                    RoundedCornerShape(Radius.small)
                ) {
                    Text(
                        item,
                        color = if (provider == item) Ink else Ink.copy(alpha = Alpha.tertiary),
                        fontSize = Type.micro,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.m))

        OutlinedTextField(
            value = groq,
            onValueChange = { groq = it; saved = false },
            label = { Text("Cle Groq", fontSize = Type.caption) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.caption)
        )

        Spacer(Modifier.height(Space.s))

        OutlinedTextField(
            value = openRouter,
            onValueChange = { openRouter = it; saved = false },
            label = { Text("Cle OpenRouter", fontSize = Type.caption) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.caption)
        )

        Spacer(Modifier.height(Space.s))

        OutlinedTextField(
            value = image,
            onValueChange = { image = it; saved = false },
            label = { Text("Cle OpenAI (images)", fontSize = Type.caption) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.caption)
        )

        Spacer(Modifier.height(Space.s))

        OutlinedTextField(
            value = model,
            onValueChange = { model = it; saved = false },
            label = { Text("Modele du chat", fontSize = Type.caption) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.caption)
        )

        Spacer(Modifier.height(Space.m))

        GlassSurface(
            Modifier
                .fillMaxWidth()
                .clickable {
                    store.groqKey = groq.trim()
                    store.openRouterKey = openRouter.trim()
                    store.imageKey = image.trim()
                    store.provider = provider
                    store.writeText("model", model.trim())
                    saved = true
                },
            RoundedCornerShape(Radius.control)
        ) {
            Box(Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                Text(if (saved) "Enregistre" else "Enregistrer", color = Ink, fontSize = Type.caption)
            }
        }

        Spacer(Modifier.height(Space.l))

        Text("Notifications", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.xs))
        Text(
            if (granted) {
                "Notifications autorisees par Android."
            } else {
                "Notifications bloquees : autorise-les pour etre prevenu."
            },
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro
        )

        Spacer(Modifier.height(Space.s))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            if (!granted) {
                SmallAction("Autoriser") { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
            SmallAction("Tester") {
                Notifications.post(context, "WIN", "Les notifications sont actives.", 4200)
            }
        }

        Spacer(Modifier.height(Space.s))

        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    notifyReply = !notifyReply
                    store.writeText("notify_reply", if (notifyReply) "1" else "0")
                }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Prevenir quand WIN repond en arriere-plan",
                color = Ink.copy(alpha = Alpha.primary),
                fontSize = Type.micro,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (notifyReply) "actif" else "muet",
                color = Ink.copy(alpha = if (notifyReply) Alpha.primary else Alpha.tertiary),
                fontSize = Type.micro,
                modifier = Modifier.padding(start = Space.m)
            )
        }

        Spacer(Modifier.height(Space.l))

        Text("Memoire de WIN", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.xs))

        if (facts.isEmpty()) {
            Text("Aucun souvenir.", color = Ink.copy(alpha = Alpha.tertiary), fontSize = Type.micro)
        } else {
            facts.forEach { fact ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        fact,
                        color = Ink.copy(alpha = Alpha.primary),
                        fontSize = Type.micro,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "retirer",
                        color = Ink.copy(alpha = Alpha.tertiary),
                        fontSize = Type.micro,
                        modifier = Modifier
                            .clickable {
                                store.forget(fact)
                                facts = store.memory()
                            }
                            .padding(start = Space.m)
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.l))

        Text(
            "Les cles sont chiffrees par Android Keystore et restent sur cet appareil.",
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro
        )

        Spacer(Modifier.height(Space.xxl))
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit) {
    GlassSurface(
        Modifier.clickable(onClick = onClick),
        RoundedCornerShape(Radius.small)
    ) {
        Text(
            label,
            color = Ink,
            fontSize = Type.micro,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}
