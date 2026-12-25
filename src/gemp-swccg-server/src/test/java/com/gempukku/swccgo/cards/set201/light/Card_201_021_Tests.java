package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_201_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "201_21");
                    put("mace", "12_13");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("maul", "11_55");
                }},
                20,
                20,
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
    public void MaceWindusLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Mace Windu's Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void MaceWindusLightsaberDeploysOnlyOnMace() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var mace = scn.GetLSCard("mace");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mace, luke);
        scn.MoveCardsToLSHand(saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(saber);
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(mace);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mace, saber));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void MaceWindusLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var mace = scn.GetLSCard("mace");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mace);
        scn.AttachCardsTo(mace, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(saber, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    private VirtualTableScenario SwungAtVader(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("mace"), scn.GetLSCard("saber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(first);
        scn.PrepareLSDestiny(second);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MaceWindusLightsaberHitsWithForfeitZeroIfTotalOfTwoDestinyExceedsDefenseValue() {
        //test1: 3 + 4 > 6; test2: 2 + 4 is not
        var scn = SwungAtVader(3, 4);
        var vader = scn.GetDSCard("vader");
        assertTrue(vader.isHit()); //test1
        assertEquals(0, scn.GetForfeit(vader)); //test1
        scn = SwungAtVader(2, 4);
        assertFalse(scn.GetDSCard("vader").isHit()); //test2
    }

    @Test
    public void MaceWindusLightsaberMaceMayAddOneToDuelTotal() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var mace = scn.GetLSCard("mace");
        var vader = scn.GetDSCard("vader");
        var maul = scn.GetDSCard("maul");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, mace, maul);
        scn.AttachCardsTo(mace, saber);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(3);
        scn.MoveCardsToTopOfDSReserveDeck(vader);
        scn.DSUseCardAction(maul, "Duel");
        scn.DSChooseCard(mace);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(saber, "Add 1 to duel total");
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.LOST_PILE, maul);
    }
}
