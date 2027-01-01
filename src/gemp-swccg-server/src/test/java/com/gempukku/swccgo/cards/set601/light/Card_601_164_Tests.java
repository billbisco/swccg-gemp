package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

/** Elegant Lightsaber */
public class Card_601_164_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_164");
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("guard", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ElegantLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Elegant Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void ElegantLightsaberDeploysOnJediOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obi"), scn.GetLSCard("card")));
    }

    /** Obi-Wan, armed, Force drains at this site. May the lightsaber add 1? */
    private boolean MayAddToForceDrain(boolean opponentsSite) {
        var scn = GetScenario();
        scn.StartGame();
        var site = opponentsSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Add 1"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ElegantLightsaberMayAddOneToForceDrainAtOpponentsSiteOnly() {
        assertTrue(MayAddToForceDrain(true));
        assertFalse(MayAddToForceDrain(false));
    }

    /** Obi-Wan swings at Vader (defense value 6) for free with these destinies. */
    private VirtualTableScenario GetShot(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("vader"), scn.GetDSCard("guard"));
        scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ElegantLightsaberHitsWhenTwoDestinyExceedDefenseValueAndTargetMayNotSatisfyAttrition() {
        var scn = GetShot(5, 2);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.game().getGameState(), scn.GetDSCard("vader")));
        assertFalse(GetShot(4, 2).GetDSCard("vader").isHit());
    }
}
