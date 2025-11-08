package mel.Polokalap.overlay.client.config;

import io.wispforest.owo.config.annotation.Config;
import io.wispforest.owo.config.annotation.Modmenu;
import io.wispforest.owo.ui.core.Color;

@Modmenu(modId = "simpleblockoverlay")
@Config(name = "main-config", wrapperName = "MainConfig")
public class Model {

    public boolean enabled = true;
    public boolean shake = true;

    public float shakeAmplifier = 10.0f;

    public Color color  = Color.ofRgb(0xFFC0CB);

}
