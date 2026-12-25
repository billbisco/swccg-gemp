package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "13_34");
                    put("obi", "13_33");
                    put("oldObi", "1_21");
                    put("plains", "12_79");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("djas", "1_171");
                    put("evazan", "1_172");
                }}
        );
    }

    @Test
    public void ObiWansLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Obi-Wan's Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void ObiWansLightsaberDeploysOnlyOnEpisodeIObiWan() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var obi = scn.GetLSCard("obi");
        var oldObi = scn.GetLSCard("oldObi");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, oldObi);
        scn.MoveCardsToLSHand(saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(saber));
        scn.MoveCardsToTopOfOwnReserveDeck(oldObi);
        scn.MoveCardsToLocation(dsSite, obi);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(saber);
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obi, saber));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ObiWansLightsaberMayAddOneToForceDrainAtNabooBattleground() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var obi = scn.GetLSCard("obi");
        var plains = scn.GetLSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, obi);
        scn.AttachCardsTo(obi, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        int base = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), plains, scn.LS));
        scn.LSForceDrainAt(plains);
        scn.DSPass();
        scn.LSUseCardAction(saber);
        scn.PassAllResponses();
        assertEquals(base + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void ObiWansLightsaberAddsNothingToForceDrainOutsideNaboo() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var obi = scn.GetLSCard("obi");
        var plains = scn.GetLSCard("plains");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(dsSite, obi);
        scn.AttachCardsTo(obi, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        int base = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS));
        scn.LSForceDrainAt(dsSite);
        scn.PassAllResponses();
        assertEquals(base, scn.GetForceDrainTotal());
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ObiWansLightsaberAddsOneAgainstDarkJediAndMakesForfeitZero() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi, vader);
        scn.AttachCardsTo(obi, saber);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void ObiWansLightsaberDoesNotAddOneAgainstOtherCharacters() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var obi = scn.GetLSCard("obi");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi, evazan);
        scn.AttachCardsTo(obi, saber);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(evazan);
        scn.PassAllResponses();
        assertFalse(evazan.isHit());
    }
}
