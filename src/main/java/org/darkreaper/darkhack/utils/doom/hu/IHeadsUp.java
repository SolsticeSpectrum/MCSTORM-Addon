package org.darkreaper.darkhack.utils.doom.hu;

import org.darkreaper.darkhack.utils.doom.doom.event_t;
import org.darkreaper.darkhack.utils.doom.rr.patch_t;
import org.darkreaper.darkhack.utils.doom.doom.SourceCode;

public interface IHeadsUp {

	void Ticker();

	void Erase();

	void Drawer();

    @SourceCode.HU_Stuff.C(SourceCode.HU_Stuff.HU_Responder)
	boolean Responder(event_t ev);

	patch_t[] getHUFonts();

	char dequeueChatChar();

	void Init();

	void setChatMacro(int i, String s);

	void Start();

	void Stop();

}
