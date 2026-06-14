package org.darkreaper.darkhack.utils.doom.wad;

import java.io.DataOutputStream;
import java.io.IOException;

public interface IWritableDoomObject {

    public void write(DataOutputStream dos) throws IOException ;
}
