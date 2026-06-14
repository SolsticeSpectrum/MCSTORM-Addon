package org.darkreaper.darkhack.utils.doom.p;

import org.darkreaper.darkhack.utils.doom.doom.thinker_t;
import org.darkreaper.darkhack.utils.doom.doom.SourceCode;

public interface ThinkerList {

    @SourceCode.P_Tick.C(SourceCode.P_Tick.P_AddThinker)
    void AddThinker(thinker_t thinker);
    @SourceCode.P_Tick.C(SourceCode.P_Tick.P_RemoveThinker)
    void RemoveThinker(thinker_t thinker);
    @SourceCode.P_Tick.C(SourceCode.P_Tick.P_InitThinkers)
    void InitThinkers();

    thinker_t getRandomThinker();
    thinker_t getThinkerCap();
}
