package com.jayway.jsonpath.internal.path;

import com.jayway.jsonpath.internal.Path;
import com.jayway.jsonpath.internal.PathRef;
import com.jayway.jsonpath.internal.function.ParamType;
import com.jayway.jsonpath.internal.function.Parameter;
import com.jayway.jsonpath.internal.function.PathFunction;
import com.jayway.jsonpath.internal.function.PathFunctionFactory;
import com.jayway.jsonpath.internal.function.latebinding.JsonLateBindingValue;
import com.jayway.jsonpath.internal.function.latebinding.PathLateBindingValue;

import java.util.ArrayList;
import java.util.List;

/**
 * Token representing a Function call to one of the functions produced via the FunctionFactory
 *
 * @see PathFunctionFactory
 *
 * Created by mattg on 6/27/15.
 */
public class FunctionPathToken extends PathToken {

    private final String functionName;
    private final String pathFragment;
    private List<Parameter> functionParams;

    public FunctionPathToken(String pathFragment, List<Parameter> parameters) {
        this.pathFragment = pathFragment + ((parameters != null && parameters.size() > 0) ? "(...)" : "()");
        if(null != pathFragment){
            functionName = pathFragment;
            functionParams = parameters;
        } else {
            functionName = null;
            functionParams = null;
        }
    }

    @Override
    public void evaluate(String currentPath, PathRef parent, Object model, EvaluationContextImpl ctx) {
        PathFunction pathFunction = PathFunctionFactory.newFunction(functionName);
        List<Parameter> parameters = evaluateParameters(ctx);
        Object result = pathFunction.invoke(currentPath, parent, model, ctx, parameters);
        ctx.addResult(currentPath + "." + functionName, parent, result);
        cleanWildcardPathToken();
        if (!isLeaf()) {
            next().evaluate(currentPath, parent, result, ctx);
        }
    }

    private void cleanWildcardPathToken() {
        if (null != functionParams && functionParams.size() > 0) {
            Path path = functionParams.get(0).getPath();
            if (null != path && !path.isFunctionPath() && path instanceof CompiledPath) {
                RootPathToken root = ((CompiledPath) path).getRoot();
                PathToken tail = root.getNext();
                while (null != tail && null != tail.getNext() ) {
                    if(tail.getNext() instanceof WildcardPathToken){
                        tail.setNext(tail.getNext().getNext());
                        break;
                    }
                    tail = tail.getNext();
                }
            }
        }
    }

    private List<Parameter> evaluateParameters(EvaluationContextImpl ctx) {
        if (functionParams == null || functionParams.isEmpty()) {
            return functionParams;
        }

        // A nested read can reuse the compiled token before the outer function is invoked.
        // Copy the argument list only when there are document-dependent values to bind.
        List<Parameter> parameters = functionParams;
        for (int i = 0; i < functionParams.size(); i++) {
            Parameter param = functionParams.get(i);
            if (param.getType() == ParamType.PATH) {
                if (parameters == functionParams) {
                    parameters = new ArrayList<>(functionParams);
                }
                Parameter bound = new Parameter(param.getPath());
                bound.setLateBinding(new PathLateBindingValue(param.getPath(), ctx.rootDocument(), ctx.configuration()));
                bound.setEvaluated(true);
                parameters.set(i, bound);
            } else if (!param.hasEvaluated()) {
                param.setLateBinding(new JsonLateBindingValue(ctx.configuration().jsonProvider(), param));
                param.setEvaluated(true);
            }
        }
        return parameters;
    }

    /**
     * Return the actual value by indicating true. If this return was false then we'd return the value in an array which
     * isn't what is desired - true indicates the raw value is returned.
     *
     * @return true if token is definite
     */
    @Override
    public boolean isTokenDefinite() {
        return true;
    }

    @Override
    public String getPathFragment() {
        return "." + pathFragment;
    }


    public void setParameters(List<Parameter> parameters) {
        this.functionParams = parameters;
    }

    public List<Parameter> getParameters() {
        return this.functionParams;
    }
    public String getFunctionName() {
        return this.functionName;
    }
}
