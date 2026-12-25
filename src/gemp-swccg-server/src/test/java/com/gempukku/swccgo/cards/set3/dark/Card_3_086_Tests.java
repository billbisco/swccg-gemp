package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** FX-10 (Effex-ten) */
public class Card_3_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                    put("gun", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("pilot", "1_165"); // Chief Bast
                    put("storm", "1_194"); // Stormtrooper
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("droid", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("card", "3_86"); // FX-10 (Effex-ten)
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
    public void FX10EffexTenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("FX-10 (Effex-ten)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MEDICAL);
        }});
    }
    private VirtualTableScenario AfterHitting(String first, String second, boolean fxNearby) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("leia"), scn.GetDSCard("storm"), scn.GetDSCard("pilot"), scn.GetDSCard("droid"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("gun"));
        scn.MoveCardsToLocation(fxNearby ? scn.GetDSCard("eisley") : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.EnsureLSForcePile(8);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard(first));
        scn.PassAllResponses();
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("gun"));
        scn.LSChooseCard(scn.GetDSCard(second));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard(first).isHit());
        assertTrue(scn.GetDSCard(second).isHit());
        scn.SkipToDamageSegment(false);
        return scn;
    }
    @Test
    public void FX10EffexTenPlacesHitCharacterForfeitedAtAdjacentSiteInUsedPileOncePerTurn() {
        var scn = AfterHitting("storm", "pilot", true);
        scn.DSChooseCard(scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("storm")));
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("pilot")));
    }
    @Test
    public void FX10EffexTenMayBeDeclined() {
        var scn = AfterHitting("storm", "pilot", true);
        scn.DSChooseCard(scn.GetDSCard("storm"));
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("storm")));
    }
    @Test
    public void FX10EffexTenDoesNotSaveHitDroid() {
        var scn = AfterHitting("droid", "pilot", true);
        scn.DSChooseCard(scn.GetDSCard("droid"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("droid")));
    }
    @Test
    public void FX10EffexTenDoesNotSaveCharacterThatIsNotHitOrIsAtDistantSite() {
        var scn = AfterHitting("droid", "pilot", true);
        scn.DSChooseCard(scn.GetDSCard("storm"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("storm")));
        scn = AfterHitting("storm", "pilot", false);
        scn.DSChooseCard(scn.GetDSCard("storm"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("storm")));
    }
}
