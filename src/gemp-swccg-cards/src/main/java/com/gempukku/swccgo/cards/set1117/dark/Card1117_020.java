package com.gempukku.swccgo.cards.set1117.dark;

import com.gempukku.swccgo.cards.set1240.dark.Card1240_041;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Set 17: The Force Unleashed
 * Type: Epic Event
 * Title: The Force Unleashed (V)
 * Same rules as the Virtual Block 4 printing 1240_41, worded as text the three Interrupts "gain".
 */
public class Card1117_020 extends Card1240_041 {
    public Card1117_020() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_17);
        setVirtualSuffix(true);
        setGameText("Deploy on table. During battle, Lightsaber Parry, Tarkin's Orders, and There Is No Conflict gain: \"If Vader or Galen present: USED: Target a vehicle or starship present. Draw destiny. If destiny > 2, target 'thrown' (hit and adds its printed defense value to your total power). LOST: Target opponent's character present and choose (then draw destiny): if destiny > ability, target 'choked' (lost); OR if destiny +1 > ability, target 'drained of life' (hit and opponent loses 2 Force).\"");
    }
}
