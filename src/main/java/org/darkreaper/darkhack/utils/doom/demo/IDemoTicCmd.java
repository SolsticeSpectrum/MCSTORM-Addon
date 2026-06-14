package org.darkreaper.darkhack.utils.doom.demo;

import org.darkreaper.darkhack.utils.doom.wad.IWritableDoomObject;
import org.darkreaper.darkhack.utils.doom.doom.ticcmd_t;

/** Demo Tic Commands can be read/written to disk/buffers,
 *  and are not necessarily equal to the in-game ticcmd_t.
 *  Thus, it's necessary for them to implement some
 *  adaptor method (both ways).
 *
 * @author admin
 *
 */

public interface IDemoTicCmd extends IWritableDoomObject{
    /** Decode this IDemoTicCmd into a standard ticcmd_t.
     *
     * @param source
     */
    public void decode(ticcmd_t dest);

    /** Encode this IDemoTicCmd from a standard ticcmd_t.
     *
     * @param dest
     */
    public void encode(ticcmd_t source);

}
