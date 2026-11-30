package bms.player.beatoraja.launcher;

import bms.player.beatoraja.AudioConfig;
import bms.player.beatoraja.AudioConfig.DriverType;
import bms.player.beatoraja.AudioConfig.FrequencyType;
import bms.player.beatoraja.audio.PortAudioDriver;
import bms.player.beatoraja.audio.SurroundSystem;
import com.portaudio.DeviceInfo;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AudioConfigurationView implements Initializable {
	private static final Logger logger = LoggerFactory.getLogger(AudioConfigurationView.class);

	@FXML
	private ComboBox<DriverType> audio;
	@FXML
	private ComboBox<String> audioname;
	@FXML
	private Spinner<Integer> audiobuffer;
	@FXML
	private Spinner<Integer> audiosim;
	@FXML
	private ComboBox<Integer> audiosamplerate;

	@FXML
	private Slider systemVolumeSlider;
	@FXML
	private Spinner<Double> systemVolumeSpinner;

	@FXML
	private Slider keyVolumeSlider;
	@FXML
	private Spinner<Double> keyVolumeSpinner;

	@FXML
	private Slider bgVolumeSlider;
	@FXML
	private Spinner<Double> bgVolumeSpinner;

	@FXML
	private CheckBox normalizeVolume;
	@FXML
	private ComboBox<FrequencyType> audioFreqOption;
	@FXML
	private ComboBox<FrequencyType> audioFastForward;
	@FXML
	private CheckBox loopResultSound;
	@FXML
	private CheckBox loopCourseResultSound;
	@FXML
	private CheckBox useSurroundAudio;
	@FXML
	private ComboBox<String> surroundSystem;
	@FXML
	private List<Slider> speakerVolumeSliders;
	@FXML
	private List<Spinner<Double>> speakerVolumeSpinners;

	private AudioConfig config;
	private int audioChannels = 2;

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		audio.getItems().setAll(DriverType.OpenAL , DriverType.PortAudio);
		audiosamplerate.getItems().setAll(null, 44100, 48000);
		surroundSystem.getItems().setAll("Upmix 7.1", "Upmix 5.1");

		audioFreqOption.getItems().setAll(FrequencyType.UNPROCESSED , FrequencyType.FREQUENCY);
		audioFastForward.getItems().setAll(FrequencyType.UNPROCESSED , FrequencyType.FREQUENCY);

		bindSliderToSpinner(systemVolumeSlider, systemVolumeSpinner);
		bindSliderToSpinner(keyVolumeSlider, keyVolumeSpinner);
		bindSliderToSpinner(bgVolumeSlider, bgVolumeSpinner);

		for(int i = 0; i < audioChannels/2; i++) {
			bindSliderToSpinner(speakerVolumeSliders.get(i), speakerVolumeSpinners.get(i));
		}
	}

	public void update(AudioConfig config) {
		this.config = config;

		this.audioChannels = SurroundSystem.getSurround(config.getSurroundSystem()).channels;
		audio.setValue(config.getDriver());
		audiobuffer.getValueFactory().setValue(config.getDeviceBufferSize());
		audiosim.getValueFactory().setValue(config.getDeviceSimultaneousSources());
		audiosamplerate.setValue(config.getSampleRate() > 0 ? config.getSampleRate() : null);
		audioFreqOption.setValue(config.getFreqOption());
		audioFastForward.setValue(config.getFastForward());
		systemVolumeSlider.setValue(config.getSystemvolume());
		keyVolumeSlider.setValue(config.getKeyvolume());
		bgVolumeSlider.setValue(config.getBgvolume());
		normalizeVolume.setSelected(config.isNormalizeVolume());
		loopResultSound.setSelected(config.isLoopResultSound());
		loopCourseResultSound.setSelected(config.isLoopCourseResultSound());
		useSurroundAudio.setSelected(config.useSurroundAudio());
		surroundSystem.setValue(config.getSurroundSystem());
		for(int i = 0; i < audioChannels/2; i++) {
			speakerVolumeSliders.get(i).setValue(config.getSpeakerVolumes()[i]);
		}

		updateAudioDriver();
		updateNormalizeVolume();
		updateSurroundSystem();
	}

	public void commit() {
		config.setDriver(audio.getValue());
		config.setDriverName(audioname.getValue());
		config.setDeviceBufferSize(audiobuffer.getValue());
		config.setDeviceSimultaneousSources(audiosim.getValue());
		config.setSampleRate(audiosamplerate.getValue() != null ? audiosamplerate.getValue() : 0);
		config.setFreqOption(audioFreqOption.getValue());
		config.setFastForward(audioFastForward.getValue());
		config.setSystemvolume((float) systemVolumeSlider.getValue());
		config.setKeyvolume((float) keyVolumeSlider.getValue());
		config.setBgvolume((float) bgVolumeSlider.getValue());
		config.setNormalizeVolume(normalizeVolume.isSelected());
		config.setLoopResultSound(loopResultSound.isSelected());
		config.setLoopCourseResultSound(loopCourseResultSound.isSelected());
		config.setUseSurroundAudio(useSurroundAudio.isSelected() && !useSurroundAudio.isDisabled());
		config.setSurroundSystem(surroundSystem.getValue());

		for(int i = 0; i < audioChannels/2; i++) {
			config.setSpeakerVolume((float) speakerVolumeSliders.get(i).getValue(), i);
			config.setEnabledSpeaker(!speakerVolumeSliders.get(i).isDisabled(), i);
		}
	}

	@FXML
	public void updateNormalizeVolume() {
		boolean enabled = normalizeVolume.isSelected();
		keyVolumeSlider.setDisable(enabled);
		keyVolumeSpinner.setDisable(enabled);
		bgVolumeSlider.setDisable(enabled);
		bgVolumeSpinner.setDisable(enabled);
	}

	@FXML
	public void updateSurroundSystem() {
		boolean enabled = useSurroundAudio.isSelected();
		surroundSystem.setDisable(!enabled);
		if(enabled) {
			int channels = SurroundSystem.getSurround(surroundSystem.getValue()).channels;
			if (channels != audioChannels)
				audioChannels = channels;
		} else if (surroundSystem.isDisabled()) {
			audioChannels = 2;
		}

		for (int i = 1; i < speakerVolumeSliders.size(); i++) {
			speakerVolumeSliders.get(i).setDisable(!enabled || !(i < audioChannels/2));
			speakerVolumeSpinners.get(i).setDisable(!enabled || !(i < audioChannels/2));
		}

	}

    @FXML
	public void updateAudioDriver() {
		switch(audio.getValue()) {
		case OpenAL:
			audioname.setDisable(true);
			audioname.getItems().clear();
			audiobuffer.setDisable(false);
			audiosim.setDisable(false);
			useSurroundAudio.setDisable(true);
			surroundSystem.setDisable(true);
			for (int i = 1; i < speakerVolumeSliders.size(); i++) {
				speakerVolumeSliders.get(i).setDisable(true);
				speakerVolumeSpinners.get(i).setDisable(true);
			}
			break;
		case PortAudio:
			try {
				DeviceInfo[] devices = PortAudioDriver.getDevices();
				List<String> drivers = new ArrayList<String>(devices.length);
				for(int i = 0;i < devices.length;i++) {
					drivers.add(devices[i].name);
				}
				if(drivers.size() == 0) {
					throw new RuntimeException("ドライバが見つかりません");
				}
				audioname.getItems().setAll(drivers);
				if(drivers.contains(config.getDriverName())) {
					audioname.setValue(config.getDriverName());
				} else {
					audioname.setValue(drivers.get(0));
				}
				audioname.setDisable(false);
				audiobuffer.setDisable(false);
				audiosim.setDisable(false);
				useSurroundAudio.setDisable(false);
				surroundSystem.setDisable(!useSurroundAudio.isSelected());
				for (int i = 1; i < speakerVolumeSliders.size(); i++) {
					speakerVolumeSliders.get(i).setDisable(!useSurroundAudio.isSelected());
					speakerVolumeSpinners.get(i).setDisable(!useSurroundAudio.isSelected());
				}

//				PortAudio.terminate();
			} catch(Throwable e) {
				logger.error("PortAudioは選択できません : {}", e.getMessage());
				audio.setValue(DriverType.OpenAL);
			}
			break;
		}
	}

	private void bindSliderToSpinner(Slider slider, Spinner<Double> spinner) {
		Bindings.bindBidirectional(
				slider.valueProperty().asObject(),
				spinner.getValueFactory().valueProperty()
		);
	}
}
