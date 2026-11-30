package bms.player.beatoraja.modmenu;

import bms.player.beatoraja.Config;
import bms.player.beatoraja.MainController;
import imgui.ImGui;
import imgui.flag.ImGuiSliderFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import imgui.type.ImFloat;
import imgui.flag.ImGuiCond;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static bms.player.beatoraja.modmenu.ImGuiRenderer.windowHeight;
import static bms.player.beatoraja.modmenu.ImGuiRenderer.windowWidth;

public class SpeakerVolumeMenu {
    private static MainController main;
    private static Config config;

    private static List<ImFloat> SPEAKER_VOLUMES;
    private static final List<String> SPEARKER_VOLUMES_LABELS =
      List.of(
        "Front Speaker Volume",
        "Center + LFE Volume",
        "Rear Speaker Volume",
        "Side Speaker Volume"
      );

    public static void show(ImBoolean showSpeakerVolumeMenuSettings) {
        float relativeX = windowWidth * 0.555f;
        float relativeY = windowHeight * 0.04f;
        ImGui.setNextWindowPos(relativeX, relativeY, ImGuiCond.FirstUseEver);

        if (ImGui.begin("Speaker Volume Settings", showSpeakerVolumeMenuSettings, ImGuiWindowFlags.AlwaysAutoResize)) {
            ImGui.text("Modify available speaker volume values manually.");
            ImGui.text("Surround Audio: " + (config.getAudioConfig().useSurroundAudio() ? "Enabled" : "Disabled"));
            ImGui.text("Surround Audio Setup: " + (config.getAudioConfig().useSurroundAudio() ? config.getAudioConfig().getSurroundSystem() : "Stereo"));
            ImGui.text("");

            IntStream.range(0, SPEAKER_VOLUMES.size())
              .forEach(i -> {
                  boolean res;

                  if(config.getAudioConfig().getEnabledSpeakers()[i]) {
                      res = ImGui.sliderFloat(
                        SPEARKER_VOLUMES_LABELS.get(i),
                        SPEAKER_VOLUMES.get(i).getData(),
                        0.0f,
                        100.0f,
                        "%.0f%%",
                        ImGuiSliderFlags.AlwaysClamp
                      );
                      if(res) {
                          config.getAudioConfig().setSpeakerVolume(SPEAKER_VOLUMES.get(i).get() / 100.0f, i);
                      }
                  }
              });

            ImGui.end();
        }
    }

    public static void setMain(MainController main) {
        SpeakerVolumeMenu.main = main;
        SpeakerVolumeMenu.config = main.getConfig();
        float[] volumes = config.getAudioConfig().getSpeakerVolumes();
        SPEAKER_VOLUMES = IntStream.range(0, volumes.length)
          .mapToObj(i -> new ImFloat(volumes[i] * 100.0f)).toList();
    }
}
