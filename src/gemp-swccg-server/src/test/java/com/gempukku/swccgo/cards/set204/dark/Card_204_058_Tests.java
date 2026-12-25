package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

/** Kylo Ren's Lightsaber */
public class Card_204_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "204_58"); // Kylo Ren's Lightsaber
                    put("kylo", "204_43"); // Kylo Ren
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KyloRensLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Kylo Ren's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.KYLOS_LIGHTSABER);
        }});
    }

    @Test
    public void KyloRensLightsaberDeploysOnlyOnKylo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("kylo"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("kylo"), scn.GetDSCard("card")));
    }

    @Test
    public void KyloRensLightsaberMayAddOneToForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"));
        scn.AttachCardsTo(scn.GetDSCard("kylo"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Add 1 to Force drain")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    /** Kylo has swung at Luke (defense value 4) for free, drawing the given two destinies. */
    private VirtualTableScenario GetSwung(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("kylo"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void KyloRensLightsaberHitsResetsForfeitAndMakesBothPlayersLoseOneForceWhenTotalDestinyExceedsDefenseValue() {
        var scn = GetSwung(3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void KyloRensLightsaberMissesWhenTotalDestinyEqualsDefenseValue() {
        var scn = GetSwung(2, 2);
        assertFalse(scn.GetLSCard("luke").isHit());
    }
}
