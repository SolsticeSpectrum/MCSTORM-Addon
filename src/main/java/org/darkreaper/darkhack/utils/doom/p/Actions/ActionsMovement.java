/*
 * Copyright (C) 1993-1996 by id Software, Inc.
 * Copyright (C) 2017 Good Sign
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.darkreaper.darkhack.utils.doom.p.Actions;

import static org.darkreaper.darkhack.utils.doom.data.Tables.finecosine;
import static org.darkreaper.darkhack.utils.doom.data.Tables.finesine;

import meteordevelopment.meteorclient.utils.player.ChatUtils;
import org.darkreaper.darkhack.utils.doom.defines.slopetype_t;
import org.darkreaper.darkhack.utils.doom.defines.statenum_t;
import org.darkreaper.darkhack.utils.doom.doom.SourceCode;
import org.darkreaper.darkhack.utils.doom.doom.player_t;
import static org.darkreaper.darkhack.utils.doom.m.fixed_t.FRACUNIT;
import static org.darkreaper.darkhack.utils.doom.m.fixed_t.FixedMul;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_EAST;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_NODIR;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_NORTH;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_SOUTH;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_SOUTHEAST;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.DI_WEST;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.diags;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.opposite;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.xspeed;
import static org.darkreaper.darkhack.utils.doom.p.ChaseDirections.yspeed;
import static org.darkreaper.darkhack.utils.doom.p.MapUtils.AproxDistance;
import org.darkreaper.darkhack.utils.doom.p.intercept_t;
import org.darkreaper.darkhack.utils.doom.p.mobj_t;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_CORPSE;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_DROPOFF;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_FLOAT;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_INFLOAT;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_MISSILE;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_NOCLIP;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_SKULLFLY;
import static org.darkreaper.darkhack.utils.doom.p.mobj_t.MF_TELEPORT;
import org.darkreaper.darkhack.utils.doom.rr.SceneRenderer;
import org.darkreaper.darkhack.utils.doom.rr.line_t;

import static org.darkreaper.darkhack.utils.doom.utils.C2JUtils.eval;

import org.darkreaper.darkhack.utils.doom.data.Defines;
import org.darkreaper.darkhack.utils.doom.data.Limits;
import org.darkreaper.darkhack.utils.doom.data.Tables;
import org.darkreaper.darkhack.utils.doom.utils.C2JUtils;
import org.darkreaper.darkhack.utils.doom.utils.TraitFactory;

public interface ActionsMovement extends ActionsPathTraverse {

    TraitFactory.ContextKey<DirType> KEY_DIRTYPE = ACTION_KEY_CHAIN.newKey(ActionsMovement.class, DirType::new);

    //
    // P_XYMovement
    //
    int STOPSPEED = 4096;
    int FRICTION = 59392;
    int FUDGE = 2048; ///(FRACUNIT/MAPFRACUNIT);

    void UnsetThingPosition(mobj_t thing);
    void ExplodeMissile(mobj_t mo);

    final class DirType {

        //dirtype
        int d1;
        int d2;
    }

    ///////////////// MOVEMENT'S ACTIONS ////////////////////////
    /**
     * If "floatok" true, move would be ok if within "tmfloorz - tmceilingz".
     */
    //
    // P_Move
    // Move in the current direction,
    // returns false if the move is blocked.
    //
    default boolean Move(mobj_t actor) {
        final Movement mov = contextRequire(KEY_MOVEMENT);
        final Spechits sp = contextRequire(KEY_SPECHITS);

        @SourceCode.fixed_t
        int tryx, tryy;
        line_t ld;

        // warning: 'catch', 'throw', and 'try'
        // are all C++ reserved words
        boolean try_ok;
        boolean good;

        if (actor.movedir == DI_NODIR) {
            return false;
        }

        if (actor.movedir >= 8) {
            ChatUtils.error("Weird actor.movedir!");
        }

        tryx = actor.x + actor.info.speed * xspeed[actor.movedir];
        tryy = actor.y + actor.info.speed * yspeed[actor.movedir];

        try_ok = this.TryMove(actor, tryx, tryy);

        if (!try_ok) {
            // open any specials
            if (eval(actor.flags & MF_FLOAT) && mov.floatok) {
                // must adjust height
                if (actor.z < mov.tmfloorz) {
                    actor.z += Defines.FLOATSPEED;
                } else {
                    actor.z -= Defines.FLOATSPEED;
                }

                actor.flags |= MF_INFLOAT;
                return true;
            }

            if (sp.numspechit == 0) {
                return false;
            }

            actor.movedir = DI_NODIR;
            good = false;
            while ((sp.numspechit--) > 0) {
                ld = sp.spechit[sp.numspechit];
                // if the special is not a door
                // that can be opened,
                // return false
                if (UseSpecialLine(actor, ld, false)) {
                    good = true;
                }
            }
            return good;
        } else {
            actor.flags &= ~MF_INFLOAT;
        }

        if (!eval(actor.flags & MF_FLOAT)) {
            actor.z = actor.floorz;
        }
        return true;
    }

    /**
     * // P_TryMove // Attempt to move to a new position, // crossing special lines unless MF_TELEPORT is set.
     *
     * @param x fixed_t
     * @param y fixed_t
     *
     */
    default boolean TryMove(mobj_t thing, @SourceCode.fixed_t int x, @SourceCode.fixed_t int y) {
        final Movement mov = contextRequire(KEY_MOVEMENT);
        final Spechits sp = contextRequire(KEY_SPECHITS);

        @SourceCode.fixed_t
        int oldx, oldy;
        boolean side, oldside; // both were int
        line_t ld;

        mov.floatok = false;
        if (!this.CheckPosition(thing, x, y)) {
            return false;       // solid wall or thing
        }
        if (!eval(thing.flags & MF_NOCLIP)) {
            if (mov.tmceilingz - mov.tmfloorz < thing.height) {
                return false;   // doesn't fit
            }
            mov.floatok = true;

            if (!eval(thing.flags & MF_TELEPORT) && mov.tmceilingz - thing.z < thing.height) {
                return false;   // mobj must lower itself to fit
            }
            if (!eval(thing.flags & MF_TELEPORT) && mov.tmfloorz - thing.z > 24 * FRACUNIT) {
                return false;   // too big a step up
            }
            if (!eval(thing.flags & (MF_DROPOFF | MF_FLOAT)) && mov.tmfloorz - mov.tmdropoffz > 24 * FRACUNIT) {
                return false;   // don't stand over a dropoff
            }
        }

        // the move is ok,
        // so link the thing into its new position
        UnsetThingPosition(thing);

        oldx = thing.x;
        oldy = thing.y;
        thing.floorz = mov.tmfloorz;
        thing.ceilingz = mov.tmceilingz;
        thing.x = x;
        thing.y = y;

        levelLoader().SetThingPosition(thing);

        // if any special lines were hit, do the effect
        if (!eval(thing.flags & (MF_TELEPORT | MF_NOCLIP))) {
            while (sp.numspechit-- > 0) {
                // see if the line was crossed
                ld = sp.spechit[sp.numspechit];
                side = ld.PointOnLineSide(thing.x, thing.y);
                oldside = ld.PointOnLineSide(oldx, oldy);
                if (side != oldside) {
                    if (ld.special != 0) {
                        CrossSpecialLine(ld, oldside ? 1 : 0, thing);
                    }
                }
            }
        }

        return true;
    }

    default void NewChaseDir(mobj_t actor) {
        final DirType dirtype = contextRequire(KEY_DIRTYPE);

        @SourceCode.fixed_t
        int deltax, deltay;

        int tdir;
        int olddir;
        // dirtypes
        int turnaround;

        if (actor.target == null) {
            ChatUtils.error("P_NewChaseDir: called with no target");
        }

        olddir = actor.movedir;
        turnaround = opposite[olddir];

        deltax = actor.target.x - actor.x;
        deltay = actor.target.y - actor.y;

        if (deltax > 10 * FRACUNIT) {
            dirtype.d1 = DI_EAST;
        } else if (deltax < -10 * FRACUNIT) {
            dirtype.d1 = DI_WEST;
        } else {
            dirtype.d1 = DI_NODIR;
        }

        if (deltay < -10 * FRACUNIT) {
            dirtype.d2 = DI_SOUTH;
        } else if (deltay > 10 * FRACUNIT) {
            dirtype.d2 = DI_NORTH;
        } else {
            dirtype.d2 = DI_NODIR;
        }

        // try direct route
        if (dirtype.d1 != DI_NODIR && dirtype.d2 != DI_NODIR) {
            actor.movedir = diags[(C2JUtils.eval(deltay < 0) << 1) + C2JUtils.eval(deltax > 0)];
            if (actor.movedir != turnaround && this.TryWalk(actor)) {
                return;
            }
        }

        // try other directions
        if (P_Random() > 200 || Math.abs(deltay) > Math.abs(deltax)) {
            tdir = dirtype.d1;
            dirtype.d1 = dirtype.d2;
            dirtype.d2 = tdir;
        }

        if (dirtype.d1 == turnaround) {
            dirtype.d1 = DI_NODIR;
        }

        if (dirtype.d2 == turnaround) {
            dirtype.d2 = DI_NODIR;
        }

        if (dirtype.d1 != DI_NODIR) {
            actor.movedir = dirtype.d1;
            if (this.TryWalk(actor)) {
                // either moved forward or attacked
                return;
            }
        }

        if (dirtype.d2 != DI_NODIR) {
            actor.movedir = dirtype.d2;

            if (this.TryWalk(actor)) {
                return;
            }
        }

        // there is no direct path to the player,
        // so pick another direction.
        if (olddir != DI_NODIR) {
            actor.movedir = olddir;

            if (this.TryWalk(actor)) {
                return;
            }
        }

        // randomly determine direction of search
        if (eval(P_Random() & 1)) {
            for (tdir = DI_EAST; tdir <= DI_SOUTHEAST; tdir++) {
                if (tdir != turnaround) {
                    actor.movedir = tdir;

                    if (TryWalk(actor)) {
                        return;
                    }
                }
            }
        } else {
            for (tdir = DI_SOUTHEAST; tdir != (DI_EAST - 1); tdir--) {
                if (tdir != turnaround) {
                    actor.movedir = tdir;

                    if (TryWalk(actor)) {
                        return;
                    }
                }
            }
        }

        if (turnaround != DI_NODIR) {
            actor.movedir = turnaround;
            if (TryWalk(actor)) {
                return;
            }
        }

        actor.movedir = DI_NODIR;  // can not move
    }

    /**
     * TryWalk Attempts to move actor on in its current (ob.moveangle) direction. If blocked by either a wall or an
     * actor returns FALSE If move is either clear or blocked only by a door, returns TRUE and sets... If a door is in
     * the way, an OpenDoor call is made to start it opening.
     */
    default boolean TryWalk(mobj_t actor) {
        if (!Move(actor)) {
            return false;
        }

        actor.movecount = P_Random() & 15;
        return true;
    }

    //
    // P_HitSlideLine
    // Adjusts the xmove / ymove
    // so that the next move will slide along the wall.
    //
    default void HitSlideLine(line_t ld) {
        final SceneRenderer<?, ?> sr = sceneRenderer();
        final SlideMove slideMove = contextRequire(KEY_SLIDEMOVE);
        boolean side;

        // all angles
        long lineangle, moveangle, deltaangle;

        @SourceCode.fixed_t
        int movelen, newlen;

        if (ld.slopetype == slopetype_t.ST_HORIZONTAL) {
            slideMove.tmymove = 0;
            return;
        }

        if (ld.slopetype == slopetype_t.ST_VERTICAL) {
            slideMove.tmxmove = 0;
            return;
        }

        side = ld.PointOnLineSide(slideMove.slidemo.x, slideMove.slidemo.y);

        lineangle = sr.PointToAngle2(0, 0, ld.dx, ld.dy);

        if (side == true) {
            lineangle += Tables.ANG180;
        }

        moveangle = sr.PointToAngle2(0, 0, slideMove.tmxmove, slideMove.tmymove);
        deltaangle = (moveangle - lineangle) & Tables.BITS32;

        if (deltaangle > Tables.ANG180) {
            deltaangle += Tables.ANG180;
        }
        //  ChatUtils.error("SlideLine: ang>ANG180");

        //lineangle >>>= ANGLETOFINESHIFT;
        //deltaangle >>>= ANGLETOFINESHIFT;
        movelen = AproxDistance(slideMove.tmxmove, slideMove.tmymove);
        newlen = FixedMul(movelen, Tables.finecosine(deltaangle));

        slideMove.tmxmove = FixedMul(newlen, Tables.finecosine(lineangle));
        slideMove.tmymove = FixedMul(newlen, Tables.finesine(lineangle));
    }

    ///(FRACUNIT/MAPFRACUNIT);
    //
    // P_SlideMove
    // The momx / momy move is bad, so try to slide
    // along a wall.
    // Find the first line hit, move flush to it,
    // and slide along it
    //
    // This is a kludgy mess.
    //
    default void SlideMove(mobj_t mo) {
        final SlideMove slideMove = contextRequire(KEY_SLIDEMOVE);
        @SourceCode.fixed_t
        int leadx, leady, trailx, traily, newx, newy;
        int hitcount;

        slideMove.slidemo = mo;
        hitcount = 0;

        do {
            if (++hitcount == 3) {
                // goto stairstep
                this.stairstep(mo);
                return;
            }     // don't loop forever

            // trace along the three leading corners
            if (mo.momx > 0) {
                leadx = mo.x + mo.radius;
                trailx = mo.x - mo.radius;
            } else {
                leadx = mo.x - mo.radius;
                trailx = mo.x + mo.radius;
            }

            if (mo.momy > 0) {
                leady = mo.y + mo.radius;
                traily = mo.y - mo.radius;
            } else {
                leady = mo.y - mo.radius;
                traily = mo.y + mo.radius;
            }

            slideMove.bestslidefrac = FRACUNIT + 1;

            PathTraverse(leadx, leady, leadx + mo.momx, leady + mo.momy, Defines.PT_ADDLINES, this::SlideTraverse);
            PathTraverse(trailx, leady, trailx + mo.momx, leady + mo.momy, Defines.PT_ADDLINES, this::SlideTraverse);
            PathTraverse(leadx, traily, leadx + mo.momx, traily + mo.momy, Defines.PT_ADDLINES, this::SlideTraverse);

            // move up to the wall
            if (slideMove.bestslidefrac == FRACUNIT + 1) {
                // the move most have hit the middle, so stairstep
                this.stairstep(mo);
                return;
            }     // don't loop forever

            // fudge a bit to make sure it doesn't hit
            slideMove.bestslidefrac -= FUDGE;
            if (slideMove.bestslidefrac > 0) {
                newx = FixedMul(mo.momx, slideMove.bestslidefrac);
                newy = FixedMul(mo.momy, slideMove.bestslidefrac);

                if (!this.TryMove(mo, mo.x + newx, mo.y + newy)) {
                    // goto stairstep
                    this.stairstep(mo);
                    return;
                }     // don't loop forever
            }

            // Now continue along the wall.
            // First calculate remainder.
            slideMove.bestslidefrac = FRACUNIT - (slideMove.bestslidefrac + FUDGE);

            if (slideMove.bestslidefrac > FRACUNIT) {
                slideMove.bestslidefrac = FRACUNIT;
            }

            if (slideMove.bestslidefrac <= 0) {
                return;
            }

            slideMove.tmxmove = FixedMul(mo.momx, slideMove.bestslidefrac);
            slideMove.tmymove = FixedMul(mo.momy, slideMove.bestslidefrac);

            HitSlideLine(slideMove.bestslideline); // clip the moves

            mo.momx = slideMove.tmxmove;
            mo.momy = slideMove.tmymove;

        } // goto retry
        while (!TryMove(mo, mo.x + slideMove.tmxmove, mo.y + slideMove.tmymove));
    }

    /**
     * Fugly "goto stairstep" simulation
     *
     * @param mo
     */
    default void stairstep(mobj_t mo) {
        if (!TryMove(mo, mo.x, mo.y + mo.momy)) {
            TryMove(mo, mo.x + mo.momx, mo.y);
        }
    }

    //
    // P_XYMovement
    //
    default void XYMovement(mobj_t mo) {
        final Movement mv = contextRequire(KEY_MOVEMENT);

        @SourceCode.fixed_t
        int ptryx, ptryy; // pointers to fixed_t ???
        @SourceCode.fixed_t
        int xmove, ymove;
        player_t player;

        if ((mo.momx == 0) && (mo.momy == 0)) {
            if ((mo.flags & MF_SKULLFLY) != 0) {
                // the skull slammed into something
                mo.flags &= ~MF_SKULLFLY;
                mo.momx = mo.momy = mo.momz = 0;

                mo.SetMobjState(mo.info.spawnstate);
            }
            return;
        }

        player = mo.player;

        if (mo.momx > Limits.MAXMOVE) {
            mo.momx = Limits.MAXMOVE;
        } else if (mo.momx < -Limits.MAXMOVE) {
            mo.momx = -Limits.MAXMOVE;
        }

        if (mo.momy > Limits.MAXMOVE) {
            mo.momy = Limits.MAXMOVE;
        } else if (mo.momy < -Limits.MAXMOVE) {
            mo.momy = -Limits.MAXMOVE;
        }

        xmove = mo.momx;
        ymove = mo.momy;

        do {
            if (xmove > Limits.MAXMOVE / 2 || ymove > Limits.MAXMOVE / 2) {
                ptryx = mo.x + xmove / 2;
                ptryy = mo.y + ymove / 2;
                xmove >>= 1;
                ymove >>= 1;
            } else {
                ptryx = mo.x + xmove;
                ptryy = mo.y + ymove;
                xmove = ymove = 0;
            }

            if (!TryMove(mo, ptryx, ptryy)) {
                // blocked move
                if (mo.player != null) {   // try to slide along it
                    SlideMove(mo);
                } else if (eval(mo.flags & MF_MISSILE)) {
                    // explode a missile
                    if (mv.ceilingline != null && mv.ceilingline.backsector != null
                        && mv.ceilingline.backsector.ceilingpic == DOOM().textureManager.getSkyFlatNum()) {
                        // Hack to prevent missiles exploding
                        // against the sky.
                        // Does not handle sky floors.
                        RemoveMobj(mo);
                        return;
                    }
                    ExplodeMissile(mo);
                } else {
                    mo.momx = mo.momy = 0;
                }
            }
        } while ((xmove | ymove) != 0);

        // slow down
        if (player != null && C2JUtils.eval(player.cheats & player_t.CF_NOMOMENTUM)) {
            // debug option for no sliding at all
            mo.momx = mo.momy = 0;
            return;
        }

        if (eval(mo.flags & (MF_MISSILE | MF_SKULLFLY))) {
            return;     // no friction for missiles ever
        }
        if (mo.z > mo.floorz) {
            return;     // no friction when airborne
        }
        if (eval(mo.flags & MF_CORPSE)) {
            // do not stop sliding
            //  if halfway off a step with some momentum
            if (mo.momx > FRACUNIT / 4
                || mo.momx < -FRACUNIT / 4
                || mo.momy > FRACUNIT / 4
                || mo.momy < -FRACUNIT / 4) {
                if (mo.floorz != mo.subsector.sector.floorheight) {
                    return;
                }
            }
        }

        if (mo.momx > -STOPSPEED && mo.momx < STOPSPEED && mo.momy > -STOPSPEED && mo.momy < STOPSPEED
            && (player == null || (player.cmd.forwardmove == 0 && player.cmd.sidemove == 0))) {
            // if in a walking frame, stop moving
            // TODO: we need a way to get state indexed inside of states[], to sim pointer arithmetic.
            // FIX: added an "id" field.
            if (player != null && player.mo.mobj_state.id - statenum_t.S_PLAY_RUN1.ordinal() < 4) {
                player.mo.SetMobjState(statenum_t.S_PLAY);
            }

            mo.momx = 0;
            mo.momy = 0;
        } else {
            mo.momx = FixedMul(mo.momx, FRICTION);
            mo.momy = FixedMul(mo.momy, FRICTION);
        }
    }

    //
    // SLIDE MOVE
    // Allows the player to slide along any angled walls.
    //
    // fixed
    //
    // PTR_SlideTraverse
    //
    @SourceCode.P_Map.C(SourceCode.P_Map.PTR_SlideTraverse)
    default boolean SlideTraverse(intercept_t in) {
        final SlideMove slideMove = contextRequire(KEY_SLIDEMOVE);
        final Movement ma = contextRequire(KEY_MOVEMENT);
        line_t li;

        if (!in.isaline) {
            ChatUtils.error("PTR_SlideTraverse: not a line?");
        }

        li = (line_t) in.d();

        if (!C2JUtils.eval(li.flags & line_t.ML_TWOSIDED)) {
            if (li.PointOnLineSide(slideMove.slidemo.x, slideMove.slidemo.y)) {
                // don't hit the back side
                return true;
            }
            return this.isblocking(in, li);
        }

        // set openrange, opentop, openbottom
        LineOpening(li);

        if ((ma.openrange < slideMove.slidemo.height)
            || // doesn't fit
            (ma.opentop - slideMove.slidemo.z < slideMove.slidemo.height)
            || // mobj is too high
            (ma.openbottom - slideMove.slidemo.z > 24 * FRACUNIT)) // too big a step up
        {
            if (in.frac < slideMove.bestslidefrac) {
                slideMove.secondslidefrac = slideMove.bestslidefrac;
                slideMove.secondslideline = slideMove.bestslideline;
                slideMove.bestslidefrac = in.frac;
                slideMove.bestslideline = li;
            }

            return false;   // stop
        } else { // this line doesn't block movement
            return true;
        }
    }
;
}
