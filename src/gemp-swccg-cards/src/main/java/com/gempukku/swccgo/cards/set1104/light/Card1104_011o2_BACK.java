package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Title: Local Uprising (V) / Liberation (V)
 * Text state: o2 (erratum of 10 June 2003; docs/legacy-versions.md "Text states")
 * <p>
 * "Each marker site (except the 1st Marker) you control with a speeder and a Rebel". The first slip (Card1104_011o_BACK)
 * counts the 1st Marker too and asks for a speeder only.
 */
public class Card1104_011o2_BACK extends Card1104_011o_BACK {
    public Card1104_011o2_BACK() {
        super();
        setGameText("While this side up, each time you must lose Force (except from your card, battle damage, or a Force Drain at a battleground) it is limited to 1. Once during each of your control phases, may use 2 Force to [upload] any card. During your control phase, opponent loses 1 Force for each marker site (except the 1st Marker) you control with a speeder and a Rebel. Flip this card if you do not control 2 exterior Hoth sites. Place out of play if 1st Marker \"blown away.\"");
        setTextState(new TextState("1104_11_BACK", "PC-E1",
                "Players Committee erratum of 10 June 2003 (rules supplement, 25 August 2003)",
                LocalDate.of(2003, 6, 10), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getMarkerSites(PhysicalCard self) {
        return Filters.and(Filters.marker_site, Filters.not(Filters.First_Marker),
                Filters.controlsWith(self.getOwner(), self, Filters.speeder), Filters.controlsWith(self.getOwner(), self, Filters.Rebel));
    }
}
