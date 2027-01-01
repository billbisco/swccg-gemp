package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("advosze", "2_82");
                    put("advosze2", "2_82");
                    put("destroyer", "1_302");
                    put("system", "8_157");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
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
    public void AdvoszeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("advosze").getBlueprint();

        assertEquals("Advosze", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ADVOSZE, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void AdvoszeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var advosze = scn.GetDSCard("advosze");
        var destroyer = scn.GetDSCard("destroyer");
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, destroyer);
        int power = scn.GetPower(destroyer);
        scn.BoardAsPilot(destroyer, advosze);
        assertEquals(power + 2, scn.GetPower(destroyer));
    }

    /** Deploys the blaster on the trooper and returns how many Force were activated beyond the cost. */
    private int ReserveDeckCardsActivated(VirtualTableScenario scn, boolean sameLocation) {
        var advosze = scn.GetDSCard("advosze");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLocation(sameLocation ? site : scn.GetLSStartingLocation(), advosze);
        scn.MoveCardsToDSHand(blaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSDeployCard(blaster);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, blaster));
        return reserve - scn.GetDSReserveDeckCount();
    }

    @Test
    public void AdvoszeActivatesOneForceWhenYouDeployWeaponFromHandAtSameLocation() {
        var scn = GetScenario();
        assertEquals(1, ReserveDeckCardsActivated(scn, true));
        assertEquals(0, ReserveDeckCardsActivated(GetScenario(), false));
    }

    @Test
    public void AdvoszeLimitOfOnePerLocation() {
        var scn = GetScenario();
        //test1: a second one may not deploy where one is, but may elsewhere
        var advosze = scn.GetDSCard("advosze");
        var advosze2 = scn.GetDSCard("advosze2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, advosze);
        scn.MoveCardsToDSHand(advosze2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(advosze2);
        assertFalse(scn.DSHasCardChoiceAvailable(site));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }
}
