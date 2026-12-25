package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Asajj Ventress' Lightsabers */
public class Card_221_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "221_9"); // Asajj Ventress' Lightsabers
                    put("ventress", "221_8"); // Asajj Ventress
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AsajjVentressLightsabersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Asajj Ventress' Lightsabers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void AsajjVentressLightsabersDeploysOnSithOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetBattle(String sith) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(sith), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard(sith), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        return scn;
    }

    private void Fire(VirtualTableScenario scn, String target, int destiny1, int destiny2) {
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AsajjVentressLightsabersMayFireTwicePerBattleOnVentressSubtractingTwoTheSecondTime() {
        var scn = GetBattle("ventress");
        Fire(scn, "luke", 3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.LSPass();
        Fire(scn, "trooper", 2, 1);
        assertFalse(scn.GetLSCard("trooper").isHit()); //3 - 2 is not more than 1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire"));
        scn = GetBattle("ventress");
        Fire(scn, "luke", 3, 2);
        scn.LSPass();
        Fire(scn, "trooper", 2, 2);
        assertTrue(scn.GetLSCard("trooper").isHit());
    }

    @Test
    public void AsajjVentressLightsabersMayFireOncePerBattleOnAnotherSith() {
        var scn = GetBattle("maul");
        Fire(scn, "luke", 3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire"));
    }

    private boolean MayAddToForceDrain(boolean opponentsSite) {
        var scn = GetScenario();
        scn.StartGame();
        var site = opponentsSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("ventress"));
        scn.AttachCardsTo(scn.GetDSCard("ventress"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        while (!scn.DSAnyDecisionsAvailable() && !scn.AwaitingLSForceLossPayment())
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Add 1 to Force drain");
    }

    @Test
    public void AsajjVentressLightsabersMayAddOneToForceDrainAtOpponentsSite() {
        assertTrue(MayAddToForceDrain(true));
        assertFalse(MayAddToForceDrain(false));
    }
}
