package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_100_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "1_100");
                    put("rebel", "1_28");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OldBenStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ben").getBlueprint();

        assertEquals("Old Ben", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private void forfeit(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl character) {
        scn.StartGame();
        scn.MoveCardsToLocation(site, character, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(character);
        scn.DSPass();
    }


    @Test
    public void OldBenRevivesACharacterJustForfeitedFromATatooineSiteForOneForce() {
        var scn = GetScenario();
        var ben = scn.GetLSCard("ben");
        var rebel = scn.GetLSCard("rebel");
        forfeit(scn, scn.GetDSStartingLocation(), rebel);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(ben, "Revive Rebel Trooper");
        scn.PassAllResponses();
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), rebel);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, ben);
    }

    @Test
    public void OldBenCannotReviveACharacterForfeitedElsewhere() {
        var scn = GetScenario();
        var ben = scn.GetLSCard("ben");
        var rebel = scn.GetLSCard("rebel");
        forfeit(scn, scn.GetLSStartingLocation(), rebel);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rebel);
        assertInHand(ben);
    }

    @Test
    public void OldBenCannotReviveObiWan() {
        var scn = GetScenario();
        var ben = scn.GetLSCard("ben");
        var obi = scn.GetLSCard("obi");
        forfeit(scn, scn.GetDSStartingLocation(), obi);
        assertInZone(Zone.LOST_PILE, obi);
        scn.PassAllResponses();
        assertInHand(ben);
    }
}
