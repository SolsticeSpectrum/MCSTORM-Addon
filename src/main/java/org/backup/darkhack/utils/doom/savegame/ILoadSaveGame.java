package org.mcstorm.utils.doom.savegame;

import org.mcstorm.utils.doom.p.ThinkerList;

public interface ILoadSaveGame {
    void setThinkerList(ThinkerList li);
    void doSave(ThinkerList li);
    void doLoad(ThinkerList li);
}
