package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("abyssin", "6_91");
                    put("myo", "1_189");
                    put("chamber", "6_162");
                }},
                20, 20,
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
    public void AbyssinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("abyssin").getBlueprint();

        assertEquals("Abyssin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ABYSSIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    @Test
    public void AbyssinGainsPowerAndForfeitWhileMyoAtAudienceChamber() {
        var scn = GetScenario();
        var abyssin = scn.GetDSCard("abyssin");
        var myo = scn.GetDSCard("myo");
        var chamber = scn.GetDSCard("chamber");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(elsewhere, abyssin, myo);
        assertEquals(2, scn.GetPower(abyssin));
        assertEquals(2, scn.GetForfeit(abyssin));

        scn.MoveCardsToLocation(chamber, myo);
        assertEquals(4, scn.GetPower(abyssin));
        assertEquals(3, scn.GetForfeit(abyssin));
    }

    /** Abyssin is forfeited in a battle against Luke. */
    private VirtualTableScenario ForfeitAbyssin(int force) {
        var scn = GetScenario();
        var abyssin = scn.GetDSCard("abyssin");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, abyssin, luke);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(force);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(abyssin);
        scn.LSPass();
        return scn;
    }

    @Test
    public void AbyssinRegeneratesToUsedPileForTwoForceWhenForfeited() {
        var scn = ForfeitAbyssin(2);
        var abyssin = scn.GetDSCard("abyssin");
        scn.DSUseCardAction(abyssin, "Regenerate");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, abyssin);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void AbyssinStaysInLostPileWhenRegenerationDeclined() {
        var scn = ForfeitAbyssin(2);
        var abyssin = scn.GetDSCard("abyssin");
        assertTrue(scn.DSCardActionAvailable(abyssin, "Regenerate"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, abyssin);
        assertEquals(2, scn.GetDSForcePileCount());
    }

    @Test
    public void AbyssinMayNotRegenerateWithOneForce() {
        var scn = ForfeitAbyssin(1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("abyssin"), "Regenerate"));
    }
}
