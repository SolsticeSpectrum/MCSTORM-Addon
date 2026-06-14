package org.darkreaper.darkhack.utils.doom.s;

import org.darkreaper.darkhack.utils.doom.p.mobj_t;
import org.darkreaper.darkhack.utils.doom.data.sounds;

/** Does nothing. Just allows me to code without
 *  commenting out ALL sound-related code. Hopefully
 *  it will be superseded by a real sound driver one day.
 *
 * @author Velktron
 *
 */

public class DummySoundDriver implements IDoomSound{

	@Override
	public void Init(int sfxVolume, int musicVolume) {
		// TODO Auto-generated method stub

	}

	@Override
	public void Start() {
		// TODO Auto-generated method stub

	}

	@Override
	public void StartSound(ISoundOrigin origin, int sound_id) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StartSound(ISoundOrigin origin, sounds.sfxenum_t sound_id) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StartSoundAtVolume(ISoundOrigin origin, int sound_id, int volume) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StopSound(ISoundOrigin origin) {
		// TODO Auto-generated method stub

	}

	@Override
	public void ChangeMusic(int musicnum, boolean looping) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StopMusic() {
		// TODO Auto-generated method stub

	}

	@Override
	public void PauseSound() {
		// TODO Auto-generated method stub

	}

	@Override
	public void ResumeSound() {
		// TODO Auto-generated method stub

	}

	@Override
	public void UpdateSounds(mobj_t listener) {
		// TODO Auto-generated method stub

	}

	@Override
	public void SetMusicVolume(int volume) {
		// TODO Auto-generated method stub

	}

	@Override
	public void SetSfxVolume(int volume) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StartMusic(int music_id) {
		// TODO Auto-generated method stub

	}

	@Override
	public void StartMusic(sounds.musicenum_t music_id) {
		// TODO Auto-generated method stub

	}

	@Override
	public void ChangeMusic(sounds.musicenum_t musicnum, boolean looping) {
		// TODO Auto-generated method stub

	}

}
